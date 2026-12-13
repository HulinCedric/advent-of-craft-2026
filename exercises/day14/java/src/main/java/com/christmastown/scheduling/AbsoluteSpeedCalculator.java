package com.christmastown.scheduling;

/**
 * Default speed calculator that uses the reindeer's base speed rating.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class AbsoluteSpeedCalculator implements SpeedCalculator {

    private static final AbsoluteSpeedCalculator INSTANCE = new AbsoluteSpeedCalculator();

    private AbsoluteSpeedCalculator() {
        // Singleton
    }

    /**
     * Returns the singleton instance.
     *
     * @return the {@code AbsoluteSpeedCalculator} instance
     */
    public static AbsoluteSpeedCalculator getInstance() {
        return INSTANCE;
    }

    @Override
    public double calculateEffectiveSpeed(Reindeer reindeer) {
        return reindeer.getSpeedRating();
    }
}
