package walkbot.api;

import walkbot.model.City;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

public class OpenMeteoClient {

    private static final String GEOCODING_URL =
            "https://geocoding-api.open-meteo.com/v1/search?count=1&language=ru&format=json&name=%s";
    private static final String FORECAST_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=%s&longitude=%s&timezone=auto&wind_speed_unit=ms&%s";
    private static final String AIR_QUALITY_URL =
            "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=%s&longitude=%s&timezone=auto"
                    + "&current=european_aqi,pm2_5,pm10";
    private static final String CURRENT_PARAMS =
            "current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code";
    private static final String HOURLY_PARAMS =
            "forecast_hours=%d&hourly=temperature_2m,apparent_temperature,precipitation_probability,"
                    + "wind_speed_10m,weather_code,is_day";
    private static final String DAILY_PARAMS =
            "forecast_days=%d&daily=temperature_2m_min,temperature_2m_max,precipitation_probability_max,weather_code";
    private static final int HTTP_OK = 200;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(TIMEOUT)
            .build();

    public String searchCity(String name) {
        String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8);
        return get(String.format(GEOCODING_URL, encoded));
    }

    public String currentWeather(City city) {
        return get(forecastUrl(city, CURRENT_PARAMS));
    }

    public String hourlyForecast(City city, int hours) {
        return get(forecastUrl(city, String.format(HOURLY_PARAMS, hours)));
    }

    public String dailyForecast(City city, int days) {
        return get(forecastUrl(city, String.format(DAILY_PARAMS, days)));
    }

    public String airQuality(City city) {
        return get(String.format(AIR_QUALITY_URL, coordinate(city.latitude()), coordinate(city.longitude())));
    }

    private String forecastUrl(City city, String params) {
        return String.format(FORECAST_URL, coordinate(city.latitude()), coordinate(city.longitude()), params);
    }

    // без Locale.ROOT в русской локали дробная часть отделится запятой
    private String coordinate(double value) {
        return String.format(Locale.ROOT, "%.4f", value);
    }

    private String get(String url) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(TIMEOUT)
                .GET()
                .build();
        HttpResponse<String> response = send(request);
        // на 400 open-meteo присылает json с причиной, его разберёт парсер
        if (response.statusCode() != HTTP_OK && response.statusCode() != HTTP_BAD_REQUEST) {
            throw new WeatherApiException("Сервис погоды ответил с кодом " + response.statusCode()
                    + ", попробуйте позже");
        }
        return response.body();
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new WeatherApiException("Не удалось связаться с сервисом погоды, проверьте интернет", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherApiException("Запрос к сервису погоды прерван", e);
        }
    }
}
