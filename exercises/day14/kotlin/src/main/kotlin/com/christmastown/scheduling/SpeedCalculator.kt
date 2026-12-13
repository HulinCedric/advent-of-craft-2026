package com.christmastown.scheduling

/**
 * Strategy interface for calculating effective speed of a reindeer.
 *
 * Different scheduling scenarios may require different speed calculation
 * approaches (e.g., accounting for wind, altitude, or gift load).
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
fun interface SpeedCalculator {

    /** Calculates the effective speed for the given reindeer. */
    fun calculateEffectiveSpeed(reindeer: Reindeer): Double

    /** Creates a comparator that orders reindeer by effective speed, fastest first. */
    fun toComparator(): Comparator<Reindeer> =
        Comparator { a, b -> calculateEffectiveSpeed(b).compareTo(calculateEffectiveSpeed(a)) }
}
