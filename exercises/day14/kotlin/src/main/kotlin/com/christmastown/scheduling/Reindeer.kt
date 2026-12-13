package com.christmastown.scheduling

/**
 * Represents a reindeer in the Christmas Town sleigh scheduling system.
 *
 * This interface defines the contract for all reindeer entities that
 * participate in the annual sleigh scheduling operation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 * @see ReindeerImpl
 * @see ReindeerFactory
 */
interface Reindeer {

    /** The unique identifier of this reindeer, never blank. */
    val identifier: String

    /** The name of this reindeer, never blank. */
    val name: String

    /** The speed rating of this reindeer in miles per hour, must be greater than zero. */
    val speedRating: Double

    /** Whether this reindeer is the lead reindeer (Rudolph). */
    val isLeadReindeer: Boolean

    /** Whether this reindeer is currently fit for duty. */
    val isFitForDuty: Boolean
}
