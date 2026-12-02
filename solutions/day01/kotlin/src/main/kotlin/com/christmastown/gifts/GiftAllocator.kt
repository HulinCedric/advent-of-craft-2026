package com.christmastown.gifts

class GiftAllocator {

    fun allocate(childName: String, age: Int, nice: Boolean): Int {
        val gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age)) *
            mayorsKidFactor(childName) +
            littleNiceBonus(nice, age)

        totalGifts += gifts
        return gifts
    }

    private fun niceBonus(nice: Boolean) = if (nice) 2 else 0

    private fun safetyToy(age: Int) = if (age < SAFETY_TOY_MAX_AGE) 1 else 0

    private fun mayorsKidFactor(childName: String) = if (childName == MAYORS_KID) 2 else 1

    private fun littleNiceBonus(nice: Boolean, age: Int) = if (nice && age < LITTLE_NICE_MAX_AGE) 1 else 0

    companion object {
        // The mayor's office reads this for the annual report. Do not remove.
        var totalGifts = 0
            private set

        private const val BASE_GIFT = 1
        // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
        private const val SAFETY_TOY_MAX_AGE = 13
        // The mayor's kid gets double (see the brief). Don't touch it.
        private const val MAYORS_KID = "Timmy"
        // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
        private const val LITTLE_NICE_MAX_AGE = 10
    }
}
