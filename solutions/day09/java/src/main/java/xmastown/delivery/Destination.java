package xmastown.delivery;

public record Destination(String city, int distanceKm, boolean crossesSea, boolean crossesOcean) {

    public static final int NEAR_FOR_DELIVERIES_LIMIT_KM = 500;

    public boolean isNearForDeliveries() {
        return distanceKm <= NEAR_FOR_DELIVERIES_LIMIT_KM;
    }

    public boolean crossesWater() {
        return crossesSea || crossesOcean;
    }

    public boolean isNear() {
        return distanceKm < 500;
    }
}
