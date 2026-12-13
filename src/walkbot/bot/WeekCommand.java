package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WeatherService;

import java.util.Optional;

public class WeekCommand extends CityAwareCommand {

    public WeekCommand(WeatherService weatherService, ChatSettings settings, WeatherFormatter formatter) {
        super(weatherService, settings, formatter);
    }

    @Override
    public String name() {
        return "week";
    }

    @Override
    public String description() {
        return "прогноз на 7 дней";
    }

    @Override
    public Optional<String> buttonLabel() {
        return Optional.of("Неделя");
    }

    @Override
    protected String execute(City city) {
        return formatter.formatWeek(city, weatherService.weekForecast(city));
    }
}
