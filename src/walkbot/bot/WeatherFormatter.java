package walkbot.bot;

import walkbot.model.AirQuality;
import walkbot.model.City;
import walkbot.model.CurrentWeather;
import walkbot.model.DailyWeather;
import walkbot.model.WalkWindow;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class WeatherFormatter {

    private static final Locale RUSSIAN = Locale.forLanguageTag("ru");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EE, d MMMM", RUSSIAN);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("d MMMM", RUSSIAN);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    public String formatCurrent(City city, CurrentWeather weather) {
        return "Сейчас в городе " + city.name() + ": " + weather.condition() + "\n"
                + "Температура: " + temperature(weather.temperature())
                + ", ощущается как " + temperature(weather.apparentTemperature()) + "\n"
                + "Ветер: " + wind(weather.windSpeed()) + "\n"
                + "Влажность: " + weather.humidity() + "%";
    }

    public String formatWeek(City city, List<DailyWeather> days) {
        StringBuilder text = new StringBuilder("Прогноз на неделю, " + city.name() + ":\n");
        for (DailyWeather day : days) {
            text.append("\n").append(day.date().format(DAY_FORMAT)).append(": ")
                    .append(temperature(day.minTemperature())).append("…")
                    .append(temperature(day.maxTemperature())).append(", ")
                    .append(day.condition())
                    .append(", осадки ").append(day.precipitationProbability()).append("%");
        }
        return text.toString();
    }

    public String formatAirQuality(City city, AirQuality air) {
        String advice = air.isGoodForWalk()
                ? "Для прогулки воздух подходит."
                : "Лучше сократить время на улице, особенно детям и аллергикам.";
        return "Качество воздуха, " + city.name() + ": " + air.level() + "\n"
                + "Европейский индекс: " + air.europeanIndex() + "\n"
                + String.format(Locale.ROOT, "PM2.5: %.1f мкг/м³, PM10: %.1f мкг/м³", air.pm25(), air.pm10()) + "\n"
                + advice;
    }

    public String formatWalk(City city, WalkWindow window) {
        StringBuilder text = new StringBuilder("Лучшее время для прогулки, " + city.name() + ":\n")
                .append(window.start().format(DATE_FORMAT)).append(", ")
                .append(window.start().format(TIME_FORMAT)).append("–")
                .append(window.end().format(TIME_FORMAT)).append("\n\n")
                .append("Температура: ").append(temperatureRange(window.minTemperature(), window.maxTemperature()))
                .append(", ощущается до ").append(temperature(window.minApparentTemperature())).append("\n")
                .append("Ветер до ").append(wind(window.maxWindSpeed())).append("\n")
                .append("Вероятность осадков до ").append(window.maxPrecipitationProbability()).append("%\n\n")
                .append("Оценка: ").append(window.score()).append("/100, ").append(window.verdict()).append("\n")
                .append("Что надеть: ").append(window.clothingAdvice());
        if (window.isInDark()) {
            text.append("\nЧасть прогулки придётся на тёмное время, возьмите что-нибудь светоотражающее.");
        }
        return text.toString();
    }

    private String temperatureRange(double min, double max) {
        if (Math.round(min) == Math.round(max)) {
            return temperature(min);
        }
        return temperature(min) + "…" + temperature(max);
    }

    private String temperature(double value) {
        long rounded = Math.round(value);
        String sign = rounded > 0 ? "+" : "";
        return sign + rounded + " °C";
    }

    private String wind(double speed) {
        return Math.round(speed) + " м/с";
    }
}
