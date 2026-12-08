package xmastown.delivery;

public class DeliveryManagerHelper {

    public static final String EMAIL = "EMAIL";
    public static final String CLASSIC_SLEIGH = "CLASSIC_SLEIGH";
    public static final String MAGIC_SLEIGH = "MAGIC_SLEIGH";
    public static final String MAGIC_TRUCK = "MAGIC_TRUCK";

    public static final int NEAR_LIMIT_KM = 500;
    public static final int MAX_CLASSIC_SLEIGH_WEIGHT = 30000;

    private DeliveryManagerHelper() {
    }

    // Converts a delivery mode into its short code
    public static String codeFor(String mode) {
        if (mode == null) {
            return null;
        }
        switch (mode) {
            case EMAIL:
                return "EML";
            case CLASSIC_SLEIGH:
                return "SLG";
            case MAGIC_SLEIGH:
                return "SLG_MAGIC";
            case MAGIC_TRUCK:
                return "TRK_MAGIC";
            default:
                return null;
        }
    }

    public static boolean isHeavy(Gift gift) {
        return gift.getWeightInGrams() > MAX_CLASSIC_SLEIGH_WEIGHT;
    }

    public static boolean isWater(Destination destination) {
        return destination.isCrossesSea() || destination.isCrossesOcean();
    }
}
