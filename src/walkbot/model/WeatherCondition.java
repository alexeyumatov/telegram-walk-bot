package walkbot.model;

public enum WeatherCondition {
    CLEAR("ясно", 0),
    PARTLY_CLOUDY("переменная облачность", 0),
    OVERCAST("пасмурно", 5),
    FOG("туман", 10),
    DRIZZLE("морось", 20),
    RAIN("дождь", 35),
    FREEZING_RAIN("ледяной дождь", 50),
    SNOW("снег", 15),
    SHOWERS("ливень", 40),
    SNOW_SHOWERS("снегопад", 30),
    THUNDERSTORM("гроза", 60);

    private final String description;
    private final int walkPenalty;

    WeatherCondition(String description, int walkPenalty) {
        this.description = description;
        this.walkPenalty = walkPenalty;
    }

    // коды WMO, которые возвращает open-meteo
    public static WeatherCondition fromCode(int code) {
        return switch (code) {
            case 0 -> CLEAR;
            case 1, 2 -> PARTLY_CLOUDY;
            case 3 -> OVERCAST;
            case 45, 48 -> FOG;
            case 51, 53, 55 -> DRIZZLE;
            case 61, 63, 65 -> RAIN;
            case 56, 57, 66, 67 -> FREEZING_RAIN;
            case 71, 73, 75, 77 -> SNOW;
            case 80, 81, 82 -> SHOWERS;
            case 85, 86 -> SNOW_SHOWERS;
            case 95, 96, 99 -> THUNDERSTORM;
            default -> throw new IllegalArgumentException("Неизвестный код погоды: " + code);
        };
    }

    public int walkPenalty() {
        return walkPenalty;
    }

    @Override
    public String toString() {
        return description;
    }
}
