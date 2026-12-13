package walkbot.model;

public record AirQuality(int europeanIndex, double pm25, double pm10) {

    private static final int[] LEVEL_LIMITS = {20, 40, 60, 80, 100};
    private static final String[] LEVEL_NAMES = {
            "хорошее", "удовлетворительное", "умеренное", "плохое", "очень плохое", "крайне плохое"
    };
    private static final int HEALTHY_LIMIT = 40;

    public AirQuality {
        if (europeanIndex < 0 || pm25 < 0 || pm10 < 0) {
            throw new IllegalArgumentException("Показатели качества воздуха не могут быть отрицательными");
        }
    }

    public String level() {
        for (int i = 0; i < LEVEL_LIMITS.length; i++) {
            if (europeanIndex <= LEVEL_LIMITS[i]) {
                return LEVEL_NAMES[i];
            }
        }
        return LEVEL_NAMES[LEVEL_NAMES.length - 1];
    }

    public boolean isGoodForWalk() {
        return europeanIndex <= HEALTHY_LIMIT;
    }
}
