package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WeatherService;

import java.util.Optional;

public class NowCommand extends CityAwareCommand {

    public NowCommand(WeatherService weatherService, ChatSettings settings, WeatherFormatter formatter) {
        super(weatherService, settings, formatter);
    }

    @Override
    public String name() {
        return "now";
    }

    @Override
    public String description() {
        return "погода прямо сейчас, можно указать другой город: " + Markup.code("/now Москва");
    }

    @Override
    public Optional<String> buttonLabel() {
        return Optional.of("Сейчас");
    }

    @Override
    protected String execute(City city) {
        return formatter.formatCurrent(city, weatherService.currentWeather(city));
    }
}
