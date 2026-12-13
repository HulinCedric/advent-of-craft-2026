package com.christmastown.scheduling;

/**
 * Default implementation of the {@link Reindeer} interface.
 * <p>
 * Encapsulates the state of a single reindeer entity within the
 * Christmas Town scheduling domain.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class ReindeerImpl implements Reindeer {

    private final String identifier;
    private final String name;
    private final double speedRating;
    private final boolean leadReindeer;
    private final boolean fitForDuty;

    /**
     * Constructs a new {@code ReindeerImpl} instance.
     *
     * @param identifier   the unique identifier
     * @param name         the reindeer name
     * @param speedRating  the speed in mph
     * @param leadReindeer whether this is the lead reindeer
     * @param fitForDuty   whether fit for duty
     * @throws IllegalArgumentException if any parameter is invalid
     */
    public ReindeerImpl(String identifier, String name, double speedRating,
                        boolean leadReindeer, boolean fitForDuty) {
        if (identifier == null || identifier.trim().isEmpty()) {
            throw new IllegalArgumentException("Reindeer identifier must not be null or blank");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Reindeer name must not be null or blank");
        }
        if (speedRating <= 0) {
            throw new IllegalArgumentException("Speed rating must be positive, got: " + speedRating);
        }
        this.identifier = identifier;
        this.name = name;
        this.speedRating = speedRating;
        this.leadReindeer = leadReindeer;
        this.fitForDuty = fitForDuty;
    }

    @Override
    public String getIdentifier() {
        return this.identifier;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public double getSpeedRating() {
        return this.speedRating;
    }

    @Override
    public boolean isLeadReindeer() {
        return this.leadReindeer;
    }

    @Override
    public boolean isFitForDuty() {
        return this.fitForDuty;
    }

    @Override
    public String toString() {
        return String.format("Reindeer[id=%s, name=%s, speed=%.1f, lead=%b, fit=%b]",
                identifier, name, speedRating, leadReindeer, fitForDuty);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReindeerImpl that = (ReindeerImpl) o;
        return identifier.equals(that.identifier);
    }

    @Override
    public int hashCode() {
        return identifier.hashCode();
    }
}
