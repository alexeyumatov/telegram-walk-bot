package walkbot.service;

import walkbot.model.HourlyWeather;
import walkbot.model.WalkWindow;

import java.util.List;
import java.util.Optional;

public class WalkPlanner {

    public static final int MIN_DURATION_HOURS = 1;
    public static final int MAX_DURATION_HOURS = 6;

    private void checkDuration(int durationHours) {
        if (durationHours < MIN_DURATION_HOURS || durationHours > MAX_DURATION_HOURS) {
            throw new IllegalArgumentException("Длительность прогулки должна быть от "
                    + MIN_DURATION_HOURS + " до " + MAX_DURATION_HOURS + " часов");
        }
    }

    public Optional<WalkWindow> findBestWindow(List<HourlyWeather> hours, int durationHours) {
        checkDuration(durationHours);
        WalkWindow best = null;
        for (int start = 0; start + durationHours <= hours.size(); start++) {
            WalkWindow window = new WalkWindow(hours.subList(start, start + durationHours));
            // при равной оценке оставляем более раннее окно
            if (best == null || window.score() > best.score()) {
                best = window;
            }
        }
        return Optional.ofNullable(best);
    }
}
