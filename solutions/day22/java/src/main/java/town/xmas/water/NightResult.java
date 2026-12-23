package town.xmas.water;

import java.util.Map;

public record NightResult(Map<Consumer, Integer> deliveries, int remainingLitres) {

    public NightResult {
        deliveries = Map.copyOf(deliveries);
    }

    public int delivered(Consumer consumer) {
        return deliveries.getOrDefault(consumer, 0);
    }

    public int totalDelivered() {
        return deliveries.values().stream().mapToInt(Integer::intValue).sum();
    }
}
