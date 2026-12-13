package com.christmastown.scheduling

import java.util.Collections

/**
 * Factory for creating [Reindeer] instances.
 *
 * Centralizes reindeer creation logic for the Christmas Town domain.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
object ReindeerFactory {

    /** Creates the full standard team of nine reindeer, as an unmodifiable list. */
    fun createStandardTeam(): List<Reindeer> =
        Collections.unmodifiableList(
            listOf(
                create("Rudolph", 55.0, true),
                create("Dasher", 42.5, false),
                create("Dancer", 41.0, false),
                create("Prancer", 43.2, false),
                create("Vixen", 39.8, false),
                create("Comet", 44.1, false),
                create("Cupid", 40.5, false),
                create("Donner", 42.0, false),
                create("Blitzen", 41.7, false),
            ),
        )

    private fun create(name: String, speed: Double, isLead: Boolean): Reindeer {
        val builder = ReindeerBuilder.aReindeer()
            .withIdentifier("R-$name")
            .withName(name)
            .withSpeedRating(speed)
        if (isLead) {
            builder.asLeadReindeer()
        }
        return builder.build()
    }
}
