package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WeatherService;

public abstract class CityAwareCommand implements Command {

    protected final WeatherService weatherService;
    protected final WeatherFormatter formatter;
    private final ChatSettings settings;

    protected CityAwareCommand(WeatherService weatherService, ChatSettings settings, WeatherFormatter formatter) {
        this.weatherService = weatherService;
        this.settings = settings;
        this.formatter = formatter;
    }

    // город из аргумента разовый и не сохраняется, чтобы можно было глянуть погоду в другом месте
    @Override
    public String execute(long chatId, String argument) {
        City city = argument.isBlank() ? settings.requireCity(chatId) : weatherService.findCity(argument);
        return execute(city);
    }

    protected abstract String execute(City city);
}
