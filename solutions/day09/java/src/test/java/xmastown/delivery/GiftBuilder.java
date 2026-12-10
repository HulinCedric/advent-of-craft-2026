package xmastown.delivery;

final class GiftBuilder {

    private final boolean digital;
    private int weightInGrams = 1200;

    private GiftBuilder(boolean digital) {
        this.digital = digital;
    }

    static GiftBuilder aParcel() {
        return new GiftBuilder(false);
    }

    static GiftBuilder aDigitalGift() {
        return new GiftBuilder(true);
    }

    GiftBuilder weighing(int grams) {
        weightInGrams = grams;
        return this;
    }

    Gift build() {
        return new Gift("G001", "Gift", weightInGrams, digital);
    }
}
