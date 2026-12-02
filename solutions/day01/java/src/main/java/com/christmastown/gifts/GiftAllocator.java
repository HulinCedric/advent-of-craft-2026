package com.christmastown.gifts;

public class GiftAllocator {

    // The mayor's office reads this for the annual report. Do not remove.
    private static int totalGifts = 0;

    private static final int BASE_GIFT = 1;
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private static final int SAFETY_TOY_MAX_AGE = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private static final String MAYORS_KID = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private static final int LITTLE_NICE_MAX_AGE = 10;

    public int allocate(String childName, int age, boolean nice) {
        int gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age))
                * mayorsKidFactor(childName)
                + littleNiceBonus(nice, age);

        totalGifts += gifts;
        return gifts;
    }

    private static int niceBonus(boolean nice) {
        return nice ? 2 : 0;
    }

    private static int safetyToy(int age) {
        return age < SAFETY_TOY_MAX_AGE ? 1 : 0;
    }

    private static int mayorsKidFactor(String childName) {
        return childName.equals(MAYORS_KID) ? 2 : 1;
    }

    private static int littleNiceBonus(boolean nice, int age) {
        return nice && age < LITTLE_NICE_MAX_AGE ? 1 : 0;
    }

    public static int getTotalGifts() {
        return totalGifts;
    }
}
