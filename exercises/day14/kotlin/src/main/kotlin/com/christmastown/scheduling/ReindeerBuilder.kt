package com.christmastown.scheduling

/**
 * Fluent builder for constructing [Reindeer] instances.
 *
 * Provides a type-safe, immutable construction path for reindeer
 * entities with sensible defaults and validation.
 *
 * ```
 * val dasher = ReindeerBuilder.aReindeer()
 *     .withIdentifier("R-001")
 *     .withName("Dasher")
 *     .withSpeedRating(42.5)
 *     .build()
 * ```
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class ReindeerBuilder private constructor() {

    private var identifier: String = ""
    private var name: String = ""
    private var speedRating: Double = 0.0
    private var leadReindeer: Boolean = false
    private var fitForDuty: Boolean = true

    /** Sets the unique identifier. */
    fun withIdentifier(identifier: String): ReindeerBuilder = apply { this.identifier = identifier }

    /** Sets the reindeer name. */
    fun withName(name: String): ReindeerBuilder = apply { this.name = name }

    /** Sets the speed rating in miles per hour. */
    fun withSpeedRating(speedRating: Double): ReindeerBuilder = apply { this.speedRating = speedRating }

    /** Marks this reindeer as the lead reindeer. */
    fun asLeadReindeer(): ReindeerBuilder = apply { this.leadReindeer = true }

    /** Marks this reindeer as not fit for duty. */
    fun unfitForDuty(): ReindeerBuilder = apply { this.fitForDuty = false }

    /**
     * Builds and returns the [Reindeer] instance.
     *
     * @throws ReindeerSchedulingException if validation fails
     */
    fun build(): Reindeer =
        try {
            ReindeerImpl(identifier, name, speedRating, leadReindeer, fitForDuty)
        } catch (e: IllegalArgumentException) {
            throw ReindeerSchedulingException("Failed to build reindeer: ${e.message}", e)
        }

    companion object {
        /** Creates a new builder instance. */
        fun aReindeer(): ReindeerBuilder = ReindeerBuilder()
    }
}
