package walkbot.model;

public record CurrentWeather(double temperature, double apparentTemperature, int humidity,
                             double windSpeed, WeatherCondition condition) {

    public CurrentWeather {
        if (condition == null) {
            throw new IllegalArgumentException("Не указано состояние погоды");
        }
    }
}
