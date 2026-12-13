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
        return Markup.bold("Сейчас, " + city.name()) + "\n"
                + Markup.italic(weather.condition().toString()) + "\n\n"
                + "Температура: " + Markup.bold(temperature(weather.temperature()))
                + ", ощущается как " + temperature(weather.apparentTemperature()) + "\n"
                + "Ветер: " + Markup.bold(wind(weather.windSpeed())) + "\n"
                + "Влажность: " + Markup.bold(weather.humidity() + "%");
    }

    public String formatWeek(City city, List<DailyWeather> days) {
        StringBuilder text = new StringBuilder(Markup.bold("Прогноз на неделю, " + city.name())).append("\n");
        for (DailyWeather day : days) {
            text.append("\n").append(Markup.bold(day.date().format(DAY_FORMAT))).append("\n")
                    .append(temperature(day.minTemperature())).append("…")
                    .append(temperature(day.maxTemperature())).append(", ")
                    .append(Markup.italic(day.condition().toString()))
                    .append(", осадки ").append(day.precipitationProbability()).append("%\n");
        }
        return text.toString().stripTrailing();
    }

    public String formatAirQuality(City city, AirQuality air) {
        String advice = air.isGoodForWalk()
                ? "Для прогулки воздух подходит."
                : "Лучше сократить время на улице, особенно детям и аллергикам.";
        return Markup.bold("Воздух, " + city.name()) + "\n\n"
                + "Качество: " + Markup.bold(air.level()) + "\n"
                + "Европейский индекс: " + Markup.bold(String.valueOf(air.europeanIndex())) + "\n"
                + String.format(Locale.ROOT, "PM2.5: %.1f мкг/м³, PM10: %.1f мкг/м³", air.pm25(), air.pm10()) + "\n\n"
                + Markup.italic(advice);
    }

    public String formatWalk(City city, WalkWindow window) {
        String period = window.start().format(DATE_FORMAT) + ", "
                + window.start().format(TIME_FORMAT) + "–" + window.end().format(TIME_FORMAT);
        StringBuilder text = new StringBuilder("Лучшее время для прогулки, ")
                .append(Markup.escape(city.name())).append(":\n")
                .append(Markup.bold(period)).append("\n\n")
                .append("Оценка: ").append(Markup.bold(window.score() + "/100")).append(", ")
                .append(Markup.italic(window.verdict().toString())).append("\n\n")
                .append("Температура: ")
                .append(Markup.bold(temperatureRange(window.minTemperature(), window.maxTemperature())))
                .append(", ощущается до ").append(temperature(window.minApparentTemperature())).append("\n")
                .append("Ветер: до ").append(Markup.bold(wind(window.maxWindSpeed()))).append("\n")
                .append("Вероятность осадков: до ")
                .append(Markup.bold(window.maxPrecipitationProbability() + "%")).append("\n\n")
                .append(Markup.bold("Что надеть:")).append(" ").append(window.clothingAdvice());
        if (window.isInDark()) {
            text.append("\n\n").append(Markup.italic(
                    "Часть прогулки придётся на тёмное время, возьмите что-нибудь светоотражающее."));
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
