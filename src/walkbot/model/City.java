package walkbot.model;

import java.util.ArrayList;
import java.util.List;

public record City(String name, String region, String country, double latitude, double longitude) {

    private static final double MAX_LATITUDE = 90;
    private static final double MAX_LONGITUDE = 180;

    public City {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("У города должно быть название");
        }
        if (Math.abs(latitude) > MAX_LATITUDE || Math.abs(longitude) > MAX_LONGITUDE) {
            throw new IllegalArgumentException("Некорректные координаты города " + name);
        }
    }

    @Override
    public String toString() {
        List<String> parts = new ArrayList<>();
        parts.add(name);
        if (region != null && !region.isBlank() && !region.equals(name)) {
            parts.add(region);
        }
        if (country != null && !country.isBlank()) {
            parts.add(country);
        }
        return String.join(", ", parts);
    }
}
