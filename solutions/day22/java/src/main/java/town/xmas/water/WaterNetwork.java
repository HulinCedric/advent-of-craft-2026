package town.xmas.water;

import java.util.List;

public record WaterNetwork(int reservoirLitres, List<Reading> readings) {

    public WaterNetwork {
        readings = List.copyOf(readings);
    }

    public int lastNight(Consumer consumer) {
        return readings.stream()
                .filter(reading -> reading.consumer() == consumer)
                .mapToInt(Reading::litres)
                .sum();
    }
}
