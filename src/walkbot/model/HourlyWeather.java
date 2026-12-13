package walkbot.model;

import java.time.LocalDateTime;

public record HourlyWeather(LocalDateTime time, double temperature, double apparentTemperature,
                            int precipitationProbability, double windSpeed,
                            WeatherCondition condition, boolean daylight) {

    private static final int MAX_SCORE = 100;
    private static final double COMFORT_MIN_TEMPERATURE = 14;
    private static final double COMFORT_MAX_TEMPERATURE = 22;
    private static final double PENALTY_PER_DEGREE = 1.5;
    private static final double CALM_WIND_SPEED = 4;
    private static final double PENALTY_PER_WIND_MS = 4;
    private static final double PENALTY_PER_PRECIPITATION_PERCENT = 0.4;
    private static final int DARKNESS_PENALTY = 15;
    private static final int MAX_PERCENT = 100;

    public HourlyWeather {
        if (time == null || condition == null) {
            throw new IllegalArgumentException("В почасовом прогнозе не хватает времени или состояния погоды");
        }
        if (precipitationProbability < 0 || precipitationProbability > MAX_PERCENT) {
            throw new IllegalArgumentException("Вероятность осадков должна быть от 0 до 100%");
        }
        if (windSpeed < 0) {
            throw new IllegalArgumentException("Скорость ветра не может быть отрицательной");
        }
    }

    public int walkScore() {
        double penalty = temperaturePenalty()
                + windPenalty()
                + precipitationProbability * PENALTY_PER_PRECIPITATION_PERCENT
                + condition.walkPenalty()
                + (daylight ? 0 : DARKNESS_PENALTY);
        return (int) Math.round(Math.max(0, MAX_SCORE - penalty));
    }

    private double temperaturePenalty() {
        if (apparentTemperature < COMFORT_MIN_TEMPERATURE) {
            return (COMFORT_MIN_TEMPERATURE - apparentTemperature) * PENALTY_PER_DEGREE;
        }
        if (apparentTemperature > COMFORT_MAX_TEMPERATURE) {
            return (apparentTemperature - COMFORT_MAX_TEMPERATURE) * PENALTY_PER_DEGREE;
        }
        return 0;
    }

    private double windPenalty() {
        return Math.max(0, windSpeed - CALM_WIND_SPEED) * PENALTY_PER_WIND_MS;
    }
}
