package walkbot.service;

import walkbot.api.OpenMeteoClient;
import walkbot.api.OpenMeteoParser;
import walkbot.model.AirQuality;
import walkbot.model.City;
import walkbot.model.CurrentWeather;
import walkbot.model.DailyWeather;
import walkbot.model.WalkWindow;

import java.util.List;
import java.util.Optional;

public class WeatherService {

    private static final int PLANNING_HORIZON_HOURS = 24;
    private static final int WEEK_DAYS = 7;

    private final OpenMeteoClient client;
    private final OpenMeteoParser parser;
    private final WalkPlanner planner;

    public WeatherService(OpenMeteoClient client, OpenMeteoParser parser, WalkPlanner planner) {
        this.client = client;
        this.parser = parser;
        this.planner = planner;
    }

    public City findCity(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Укажите название города, например: /city Екатеринбург");
        }
        String query = name.strip();
        return parser.parseCity(client.searchCity(query))
                .orElseThrow(() -> new IllegalArgumentException("Город «" + query + "» не найден, "
                        + "проверьте название"));
    }

    public CurrentWeather currentWeather(City city) {
        return parser.parseCurrent(client.currentWeather(city));
    }

    public List<DailyWeather> weekForecast(City city) {
        return parser.parseDaily(client.dailyForecast(city, WEEK_DAYS));
    }

    public AirQuality airQuality(City city) {
        return parser.parseAirQuality(client.airQuality(city));
    }

    public Optional<WalkWindow> bestWalk(City city, int durationHours) {
        return planner.findBestWindow(parser.parseHourly(client.hourlyForecast(city, PLANNING_HORIZON_HOURS)),
                durationHours);
    }
}
