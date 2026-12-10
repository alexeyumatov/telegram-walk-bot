package walkbot.bot;

import walkbot.model.City;
import walkbot.service.ChatSettings;
import walkbot.service.WeatherService;

public class CityCommand implements Command {

    private final WeatherService weatherService;
    private final ChatSettings settings;

    public CityCommand(WeatherService weatherService, ChatSettings settings) {
        this.weatherService = weatherService;
        this.settings = settings;
    }

    @Override
    public String name() {
        return "city";
    }

    @Override
    public String description() {
        return "выбрать город, например: /city Екатеринбург";
    }

    @Override
    public String execute(long chatId, String argument) {
        if (argument.isBlank()) {
            return settings.city(chatId)
                    .map(city -> "Текущий город: " + city + "\nЧтобы сменить, напишите /city и название")
                    .orElse("Город пока не выбран. Напишите, например: /city Екатеринбург");
        }
        City city = weatherService.findCity(argument);
        settings.setCity(chatId, city);
        return "Город выбран: " + city;
    }
}
