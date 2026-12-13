package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WalkPlanner;
import walkbot.service.WeatherService;

import java.util.Optional;

public class WalkCommand implements Command {

    private static final int DEFAULT_DURATION_HOURS = 1;

    private final WeatherService weatherService;
    private final ChatSettings settings;
    private final WeatherFormatter formatter;

    public WalkCommand(WeatherService weatherService, ChatSettings settings, WeatherFormatter formatter) {
        this.weatherService = weatherService;
        this.settings = settings;
        this.formatter = formatter;
    }

    @Override
    public String name() {
        return "walk";
    }

    @Override
    public String description() {
        return "лучшее время для прогулки в ближайшие сутки, можно указать длительность от "
                + WalkPlanner.MIN_DURATION_HOURS + " до " + WalkPlanner.MAX_DURATION_HOURS + " часов: " + Markup.code("/walk 2");
    }

    @Override
    public Optional<String> buttonLabel() {
        return Optional.of("Прогулка");
    }

    @Override
    public String execute(long chatId, String argument) {
        int duration = argument.isBlank() ? DEFAULT_DURATION_HOURS : parseDuration(argument);
        City city = settings.requireCity(chatId);
        return weatherService.bestWalk(city, duration)
                .map(window -> formatter.formatWalk(city, window))
                .orElse("Прогноза не хватает, чтобы подобрать окно такой длины, попробуйте покороче");
    }

    private int parseDuration(String argument) {
        try {
            return Integer.parseInt(argument.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Длительность укажите числом часов, например: /walk 2");
        }
    }
}
