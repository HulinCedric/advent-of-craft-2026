package com.christmastown.scheduling;

import java.util.Comparator;

/**
 * Strategy interface for calculating effective speed of a reindeer.
 * <p>
 * Different scheduling scenarios may require different speed calculation
 * approaches (e.g., accounting for wind, altitude, or gift load).
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
@FunctionalInterface
public interface SpeedCalculator {

    /**
     * Calculates the effective speed for the given reindeer.
     *
     * @param reindeer the reindeer to calculate speed for
     * @return the effective speed value
     */
    double calculateEffectiveSpeed(Reindeer reindeer);

    /**
     * Creates a comparator based on this speed calculator.
     *
     * @return a {@link Comparator} that orders reindeer by effective speed
     */
    default Comparator<Reindeer> toComparator() {
        return (a, b) -> Double.compare(
                calculateEffectiveSpeed(b),
                calculateEffectiveSpeed(a)
        );
    }
}
