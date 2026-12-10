package walkbot.model;

import java.time.LocalDateTime;
import java.util.List;

public class WalkWindow {

    private final List<HourlyWeather> hours;

    public WalkWindow(List<HourlyWeather> hours) {
        if (hours == null || hours.isEmpty()) {
            throw new IllegalArgumentException("Окно прогулки должно содержать хотя бы один час");
        }
        this.hours = List.copyOf(hours);
    }

    public LocalDateTime start() {
        return hours.get(0).time();
    }

    public LocalDateTime end() {
        return hours.get(hours.size() - 1).time().plusHours(1);
    }

    public int score() {
        int total = 0;
        for (HourlyWeather hour : hours) {
            total += hour.walkScore();
        }
        return Math.round((float) total / hours.size());
    }

    public WalkVerdict verdict() {
        return WalkVerdict.forScore(score());
    }

    public double minTemperature() {
        double min = Double.MAX_VALUE;
        for (HourlyWeather hour : hours) {
            min = Math.min(min, hour.temperature());
        }
        return min;
    }

    public double maxTemperature() {
        double max = -Double.MAX_VALUE;
        for (HourlyWeather hour : hours) {
            max = Math.max(max, hour.temperature());
        }
        return max;
    }

    public double minApparentTemperature() {
        double min = Double.MAX_VALUE;
        for (HourlyWeather hour : hours) {
            min = Math.min(min, hour.apparentTemperature());
        }
        return min;
    }

    public int maxPrecipitationProbability() {
        int max = 0;
        for (HourlyWeather hour : hours) {
            max = Math.max(max, hour.precipitationProbability());
        }
        return max;
    }

    public double maxWindSpeed() {
        double max = 0;
        for (HourlyWeather hour : hours) {
            max = Math.max(max, hour.windSpeed());
        }
        return max;
    }

    // одеваемся по самому холодному часу прогулки
    public ClothingAdvice clothingAdvice() {
        return ClothingAdvice.forTemperature(minApparentTemperature());
    }

    public boolean isInDark() {
        for (HourlyWeather hour : hours) {
            if (!hour.daylight()) {
                return true;
            }
        }
        return false;
    }
}
