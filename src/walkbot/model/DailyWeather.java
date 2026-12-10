package walkbot.model;

import java.time.LocalDate;

public record DailyWeather(LocalDate date, double minTemperature, double maxTemperature,
                           int precipitationProbability, WeatherCondition condition) {

    public DailyWeather {
        if (date == null || condition == null) {
            throw new IllegalArgumentException("В прогнозе на день не хватает даты или состояния погоды");
        }
        if (minTemperature > maxTemperature) {
            throw new IllegalArgumentException("Минимальная температура больше максимальной на " + date);
        }
    }
}
