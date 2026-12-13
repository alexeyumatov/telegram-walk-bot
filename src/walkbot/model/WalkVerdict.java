package walkbot.model;

public enum WalkVerdict {
    GREAT(75, "отличное время для прогулки"),
    GOOD(50, "можно спокойно гулять"),
    SO_SO(25, "так себе, лучше выйти ненадолго"),
    BAD(0, "лучше остаться дома");

    private final int minScore;
    private final String description;

    WalkVerdict(int minScore, String description) {
        this.minScore = minScore;
        this.description = description;
    }

    public static WalkVerdict forScore(int score) {
        for (WalkVerdict verdict : values()) {
            if (score >= verdict.minScore) {
                return verdict;
            }
        }
        throw new IllegalArgumentException("Оценка не может быть отрицательной: " + score);
    }

    @Override
    public String toString() {
        return description;
    }
}
