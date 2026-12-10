package walkbot.service;

import walkbot.model.City;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ChatSettings {

    private final Map<Long, City> cities = new HashMap<>();

    public void setCity(long chatId, City city) {
        if (city == null) {
            throw new IllegalArgumentException("Город не указан");
        }
        cities.put(chatId, city);
    }

    public Optional<City> city(long chatId) {
        return Optional.ofNullable(cities.get(chatId));
    }

    public City requireCity(long chatId) {
        return city(chatId).orElseThrow(() -> new IllegalStateException(
                "Сначала выберите город командой /city, например: /city Екатеринбург"));
    }
}
