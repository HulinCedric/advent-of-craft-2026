package com.christmastown.scheduling

/**
 * Default speed calculator that uses the reindeer's base speed rating.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class AbsoluteSpeedCalculator private constructor() : SpeedCalculator {

    override fun calculateEffectiveSpeed(reindeer: Reindeer): Double = reindeer.speedRating

    companion object {
        private val INSTANCE = AbsoluteSpeedCalculator()

        /** Returns the singleton instance. */
        fun getInstance(): AbsoluteSpeedCalculator = INSTANCE
    }
}
