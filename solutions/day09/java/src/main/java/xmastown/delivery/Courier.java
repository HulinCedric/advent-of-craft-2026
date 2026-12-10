package xmastown.delivery;

import java.util.function.BiPredicate;

public enum Courier {

    EMAIL("EML", (gift, destination) -> gift.digital()),
    DRONE("DRN", (gift, destination) -> isNearForDeliveries(destination) && gift.fitsADrone()),
    CLASSIC_SLEIGH("SLG", (gift, destination) ->
            isNearForDeliveries(destination) && gift.fitsAClassicSleigh() && !gift.fitsADrone()),
    MAGIC_SLEIGH_FOR_HEAVY_GIFTS("SLG_MAGIC", (gift, destination) ->
            isNearForDeliveries(destination) && !gift.fitsAClassicSleigh()),
    MAGIC_SLEIGH_ACROSS_WATER("SLG_MAGIC", (gift, destination) -> destination != null && destination.crossesWater()),
    MAGIC_TRUCK("TRK_MAGIC", (gift, destination) -> gift.digital() || destination != null);

    private final String ledgerCode;
    private final BiPredicate<Gift, Destination> carries;

    Courier(String ledgerCode, BiPredicate<Gift, Destination> carries) {
        this.ledgerCode = ledgerCode;
        this.carries = carries;
    }

    public String ledgerCode() {
        return ledgerCode;
    }

    public boolean carries(Gift gift, Destination destination) {
        return carries.test(gift, destination);
    }

    private static boolean isNearForDeliveries(Destination destination) {
        return destination != null && destination.isNearForDeliveries();
    }
}
