package xmastown.delivery;

import java.util.List;

public class DeliveryPlanner {

    private static final List<Courier> COURIERS = List.of(
            Courier.EMAIL,
            Courier.DRONE,
            Courier.CLASSIC_SLEIGH,
            Courier.MAGIC_SLEIGH_FOR_HEAVY_GIFTS,
            Courier.MAGIC_SLEIGH_ACROSS_WATER,
            Courier.MAGIC_TRUCK);

    private final DeliveryLedger ledger;
    private boolean verbose = false;

    public DeliveryPlanner(DeliveryLedger ledger) {
        this.ledger = ledger;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public void chooseDeliveryMethod(Gift gift, Destination destination) {
        if (gift == null) {
            return;
        }
        recordCouriers(gift, destination);
        reportWhenSkipped(gift, destination);
    }

    private void recordCouriers(Gift gift, Destination destination) {
        COURIERS.stream()
                .filter(courier -> courier.carries(gift, destination))
                .forEach(courier -> ledger.record(gift, courier.ledgerCode()));
    }

    private void reportWhenSkipped(Gift gift, Destination destination) {
        if (verbose && !Courier.MAGIC_TRUCK.carries(gift, destination)) {
            System.out.println("No destination for " + gift.id() + ", skipped");
        }
    }
}
