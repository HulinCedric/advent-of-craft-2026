package com.christmastown.scheduling

import java.util.Locale

/**
 * Default implementation of the [Reindeer] interface.
 *
 * Encapsulates the state of a single reindeer entity within the
 * Christmas Town scheduling domain.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 * @throws IllegalArgumentException if any parameter is invalid
 */
class ReindeerImpl(
    override val identifier: String,
    override val name: String,
    override val speedRating: Double,
    override val isLeadReindeer: Boolean,
    override val isFitForDuty: Boolean,
) : Reindeer {

    init {
        require(identifier.isNotBlank()) { "Reindeer identifier must not be null or blank" }
        require(name.isNotBlank()) { "Reindeer name must not be null or blank" }
        require(speedRating > 0) { "Speed rating must be positive, got: $speedRating" }
    }

    override fun toString(): String =
        String.format(
            Locale.ROOT,
            "Reindeer[id=%s, name=%s, speed=%.1f, lead=%b, fit=%b]",
            identifier, name, speedRating, isLeadReindeer, isFitForDuty,
        )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || javaClass != other.javaClass) return false
        return identifier == (other as ReindeerImpl).identifier
    }

    override fun hashCode(): Int = identifier.hashCode()
}
