package com.christmastown.scheduling;

import java.util.Collections;
import java.util.List;

/**
 * Immutable result wrapper for scheduling operations.
 * <p>
 * Encapsulates the outcome of a scheduling attempt, including
 * success/failure status and the resulting formation.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public final class SchedulingResult {

    private final boolean success;
    private final List<Reindeer> formation;
    private final String errorMessage;

    private SchedulingResult(boolean success, List<Reindeer> formation, String errorMessage) {
        this.success = success;
        this.formation = formation;
        this.errorMessage = errorMessage;
    }

    /**
     * Creates a successful result.
     *
     * @param formation the sleigh formation
     * @return a successful {@code SchedulingResult}
     */
    public static SchedulingResult success(List<Reindeer> formation) {
        return new SchedulingResult(true, Collections.unmodifiableList(formation), null);
    }

    /**
     * Creates a failed result.
     *
     * @param errorMessage the error description
     * @return a failed {@code SchedulingResult}
     */
    public static SchedulingResult failure(String errorMessage) {
        return new SchedulingResult(false, Collections.emptyList(), errorMessage);
    }

    /**
     * @return {@code true} if scheduling succeeded
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * @return the sleigh formation (empty on failure)
     */
    public List<Reindeer> getFormation() {
        return formation;
    }

    /**
     * @return the error message, or {@code null} on success
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Returns the formation or throws if this result represents a failure.
     *
     * @return the formation list
     * @throws ReindeerSchedulingException if this result is a failure
     */
    public List<Reindeer> getFormationOrThrow() {
        if (!success) {
            throw new ReindeerSchedulingException("Scheduling failed: " + errorMessage);
        }
        return formation;
    }

    @Override
    public String toString() {
        if (success) {
            return "SchedulingResult[SUCCESS, formation=" + formation.size() + " reindeer]";
        }
        return "SchedulingResult[FAILED, error=" + errorMessage + "]";
    }
}
