package walkbot.model;

public enum ClothingAdvice {
    EXTREME_COLD(-20, "пуховик, термобельё, шапка, шарф и варежки"),
    COLD(-10, "тёплая зимняя куртка, шапка и перчатки"),
    FROST(0, "зимняя куртка и шапка"),
    CHILLY(10, "демисезонная куртка"),
    COOL(18, "лёгкая куртка или кофта"),
    WARM(25, "футболка и что-нибудь на случай ветра"),
    HOT(Double.MAX_VALUE, "лёгкая одежда, головной убор и вода");

    private final double upperTemperature;
    private final String description;

    ClothingAdvice(double upperTemperature, String description) {
        this.upperTemperature = upperTemperature;
        this.description = description;
    }

    public static ClothingAdvice forTemperature(double apparentTemperature) {
        for (ClothingAdvice advice : values()) {
            if (apparentTemperature < advice.upperTemperature) {
                return advice;
            }
        }
        return HOT;
    }

    @Override
    public String toString() {
        return description;
    }
}
