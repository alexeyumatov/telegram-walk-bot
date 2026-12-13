package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WeatherService;

import java.util.Optional;

public class AirCommand extends CityAwareCommand {

    public AirCommand(WeatherService weatherService, ChatSettings settings, WeatherFormatter formatter) {
        super(weatherService, settings, formatter);
    }

    @Override
    public String name() {
        return "air";
    }

    @Override
    public String description() {
        return "качество воздуха";
    }

    @Override
    public Optional<String> buttonLabel() {
        return Optional.of("Воздух");
    }

    @Override
    protected String execute(City city) {
        return formatter.formatAirQuality(city, weatherService.airQuality(city));
    }
}
