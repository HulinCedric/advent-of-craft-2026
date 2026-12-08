package xmastown.delivery;

public class DeliveryPlanner {

    private final DeliveryLedger ledger;
    private boolean verbose = false;

    public DeliveryPlanner(DeliveryLedger ledger) {
        this.ledger = ledger;
    }

    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }

    public void chooseDeliveryMethod(Gift gift, Destination destination) {
        if (gift != null) {
            if (gift.isDigital()) {
                String code = DeliveryManagerHelper.codeFor(DeliveryManagerHelper.EMAIL);
                if (code != null) {
                    ledger.record(gift, code);
                }
            }
            if (destination != null) {
                if (destination.getDistanceKm() <= DeliveryManagerHelper.NEAR_LIMIT_KM) {
                    if (DeliveryManagerHelper.isHeavy(gift)) {
                        ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
                    } else {
                        ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.CLASSIC_SLEIGH));
                    }
                }
                if (DeliveryManagerHelper.isWater(destination)) {
                    ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
                }
            } else {
                if (!gift.isDigital()) {
                    if (verbose) {
                        System.out.println("No destination for " + gift.getId() + ", skipped");
                    }
                    return;
                }
            }
            ledger.record(gift, DeliveryManagerHelper.codeFor(DeliveryManagerHelper.MAGIC_TRUCK));
        }
    }
}
