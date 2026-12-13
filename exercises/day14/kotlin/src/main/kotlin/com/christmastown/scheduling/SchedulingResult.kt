package com.christmastown.scheduling

import java.util.Collections

/**
 * Immutable result wrapper for scheduling operations.
 *
 * Encapsulates the outcome of a scheduling attempt, including
 * success/failure status and the resulting formation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class SchedulingResult private constructor(
    /** `true` if scheduling succeeded. */
    val isSuccess: Boolean,
    /** The sleigh formation (empty on failure). */
    val formation: List<Reindeer>,
    /** The error message, or `null` on success. */
    val errorMessage: String?,
) {

    /**
     * Returns the formation or throws if this result represents a failure.
     *
     * @throws ReindeerSchedulingException if this result is a failure
     */
    fun getFormationOrThrow(): List<Reindeer> {
        if (!isSuccess) {
            throw ReindeerSchedulingException("Scheduling failed: $errorMessage")
        }
        return formation
    }

    override fun toString(): String =
        if (isSuccess) {
            "SchedulingResult[SUCCESS, formation=${formation.size} reindeer]"
        } else {
            "SchedulingResult[FAILED, error=$errorMessage]"
        }

    companion object {
        /** Creates a successful result. */
        fun success(formation: List<Reindeer>): SchedulingResult =
            SchedulingResult(true, Collections.unmodifiableList(formation), null)

        /** Creates a failed result. */
        fun failure(errorMessage: String): SchedulingResult =
            SchedulingResult(false, emptyList(), errorMessage)
    }
}
