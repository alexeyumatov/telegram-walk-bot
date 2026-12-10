package walkbot.api;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import walkbot.model.AirQuality;
import walkbot.model.City;
import walkbot.model.CurrentWeather;
import walkbot.model.DailyWeather;
import walkbot.model.HourlyWeather;
import walkbot.model.WeatherCondition;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OpenMeteoParser {

    private final Gson gson = new Gson();

    public Optional<City> parseCity(String json) {
        GeocodingResponse response = read(json, GeocodingResponse.class);
        // если ничего не найдено, open-meteo просто не присылает поле results
        if (response.results() == null || response.results().isEmpty()) {
            return Optional.empty();
        }
        Place place = response.results().get(0);
        return Optional.of(new City(place.name(), place.region(), place.country(),
                place.latitude(), place.longitude()));
    }

    public CurrentWeather parseCurrent(String json) {
        ForecastResponse response = read(json, ForecastResponse.class);
        Current current = response.current();
        if (current == null) {
            throw new WeatherApiException("В ответе нет текущей погоды");
        }
        return new CurrentWeather(
                required(current.temperature()),
                required(current.apparentTemperature()),
                (int) Math.round(required(current.humidity())),
                required(current.windSpeed()),
                condition(required(current.weatherCode())));
    }

    public List<HourlyWeather> parseHourly(String json) {
        ForecastResponse response = read(json, ForecastResponse.class);
        Hourly hourly = response.hourly();
        if (hourly == null || hourly.time() == null) {
            throw new WeatherApiException("В ответе нет почасового прогноза");
        }
        List<HourlyWeather> hours = new ArrayList<>();
        for (int i = 0; i < hourly.time().size(); i++) {
            hours.add(new HourlyWeather(
                    dateTime(hourly.time().get(i)),
                    required(at(hourly.temperature(), i)),
                    required(at(hourly.apparentTemperature(), i)),
                    probability(at(hourly.precipitationProbability(), i)),
                    required(at(hourly.windSpeed(), i)),
                    condition(required(at(hourly.weatherCode(), i))),
                    required(at(hourly.isDay(), i)) > 0));
        }
        return List.copyOf(hours);
    }

    public List<DailyWeather> parseDaily(String json) {
        ForecastResponse response = read(json, ForecastResponse.class);
        Daily daily = response.daily();
        if (daily == null || daily.time() == null) {
            throw new WeatherApiException("В ответе нет прогноза по дням");
        }
        List<DailyWeather> days = new ArrayList<>();
        for (int i = 0; i < daily.time().size(); i++) {
            days.add(new DailyWeather(
                    date(daily.time().get(i)),
                    required(at(daily.minTemperature(), i)),
                    required(at(daily.maxTemperature(), i)),
                    probability(at(daily.precipitationProbability(), i)),
                    condition(required(at(daily.weatherCode(), i)))));
        }
        return List.copyOf(days);
    }

    public AirQuality parseAirQuality(String json) {
        AirQualityResponse response = read(json, AirQualityResponse.class);
        AirCurrent current = response.current();
        if (current == null) {
            throw new WeatherApiException("В ответе нет данных о качестве воздуха");
        }
        return new AirQuality(
                (int) Math.round(required(current.europeanIndex())),
                required(current.pm25()),
                required(current.pm10()));
    }

    private <T extends ApiResponse> T read(String json, Class<T> type) {
        T response;
        try {
            response = gson.fromJson(json, type);
        } catch (JsonParseException e) {
            throw new WeatherApiException("Не удалось разобрать ответ сервиса погоды", e);
        }
        if (response == null) {
            throw new WeatherApiException("Сервис погоды вернул пустой ответ");
        }
        if (response.error()) {
            throw new WeatherApiException("Сервис погоды вернул ошибку: " + response.reason());
        }
        return response;
    }

    private Double at(List<Double> values, int index) {
        if (values == null || index >= values.size()) {
            throw new WeatherApiException("Прогноз пришёл неполным");
        }
        return values.get(index);
    }

    private double required(Double value) {
        if (value == null) {
            throw new WeatherApiException("Прогноз пришёл неполным");
        }
        return value;
    }

    // для дальних часов вероятность осадков бывает не посчитана, считаем её нулевой
    private int probability(Double value) {
        return value == null ? 0 : (int) Math.round(value);
    }

    private WeatherCondition condition(double code) {
        try {
            return WeatherCondition.fromCode((int) code);
        } catch (IllegalArgumentException e) {
            throw new WeatherApiException(e.getMessage(), e);
        }
    }

    private LocalDateTime dateTime(String value) {
        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new WeatherApiException("Сервис погоды прислал время в неизвестном формате", e);
        }
    }

    private LocalDate date(String value) {
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new WeatherApiException("Сервис погоды прислал дату в неизвестном формате", e);
        }
    }

    private interface ApiResponse {
        boolean error();

        String reason();
    }

    private record GeocodingResponse(List<Place> results, boolean error, String reason) implements ApiResponse {
    }

    private record Place(String name, @SerializedName("admin1") String region, String country,
                         double latitude, double longitude) {
    }

    private record ForecastResponse(Current current, Hourly hourly, Daily daily, boolean error, String reason)
            implements ApiResponse {
    }

    private record Current(
            @SerializedName("temperature_2m") Double temperature,
            @SerializedName("apparent_temperature") Double apparentTemperature,
            @SerializedName("relative_humidity_2m") Double humidity,
            @SerializedName("wind_speed_10m") Double windSpeed,
            @SerializedName("weather_code") Double weatherCode) {
    }

    private record Hourly(
            List<String> time,
            @SerializedName("temperature_2m") List<Double> temperature,
            @SerializedName("apparent_temperature") List<Double> apparentTemperature,
            @SerializedName("precipitation_probability") List<Double> precipitationProbability,
            @SerializedName("wind_speed_10m") List<Double> windSpeed,
            @SerializedName("weather_code") List<Double> weatherCode,
            @SerializedName("is_day") List<Double> isDay) {
    }

    private record Daily(
            List<String> time,
            @SerializedName("temperature_2m_min") List<Double> minTemperature,
            @SerializedName("temperature_2m_max") List<Double> maxTemperature,
            @SerializedName("precipitation_probability_max") List<Double> precipitationProbability,
            @SerializedName("weather_code") List<Double> weatherCode) {
    }

    private record AirQualityResponse(AirCurrent current, boolean error, String reason) implements ApiResponse {
    }

    private record AirCurrent(
            @SerializedName("european_aqi") Double europeanIndex,
            @SerializedName("pm2_5") Double pm25,
            Double pm10) {
    }
}
