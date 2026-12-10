package xmastown.delivery;

public record Gift(String id, String name, int weightInGrams, boolean digital) {

    public static final int CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS = 30_000;
    public static final int DRONE_WEIGHT_LIMIT_IN_GRAMS = 1_000;

    public boolean fitsAClassicSleigh() {
        return weightInGrams <= CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS;
    }

    public boolean fitsADrone() {
        return !digital && weightInGrams < DRONE_WEIGHT_LIMIT_IN_GRAMS;
    }
}
