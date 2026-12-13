package com.christmastown.scheduling;

/**
 * Represents a reindeer in the Christmas Town sleigh scheduling system.
 * <p>
 * This interface defines the contract for all reindeer entities that
 * participate in the annual sleigh scheduling operation.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 * @see ReindeerImpl
 * @see ReindeerFactory
 */
public interface Reindeer {

    /**
     * Retrieves the unique identifier of this reindeer.
     *
     * @return the unique identifier, never {@code null}
     */
    String getIdentifier();

    /**
     * Retrieves the name of this reindeer.
     *
     * @return the name, never {@code null}
     */
    String getName();

    /**
     * Retrieves the speed rating of this reindeer in miles per hour.
     *
     * @return the speed rating, must be greater than zero
     */
    double getSpeedRating();

    /**
     * Determines whether this reindeer is the lead reindeer (Rudolph).
     *
     * @return {@code true} if this reindeer is Rudolph, {@code false} otherwise
     */
    boolean isLeadReindeer();

    /**
     * Determines whether this reindeer is currently fit for duty.
     *
     * @return {@code true} if fit for duty, {@code false} otherwise
     */
    boolean isFitForDuty();
}
