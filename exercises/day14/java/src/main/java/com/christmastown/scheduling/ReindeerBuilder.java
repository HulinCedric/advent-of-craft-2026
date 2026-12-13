package com.christmastown.scheduling;

/**
 * Fluent builder for constructing {@link Reindeer} instances.
 * <p>
 * Provides a type-safe, immutable construction path for reindeer
 * entities with sensible defaults and validation.
 * </p>
 *
 * <pre>{@code
 * Reindeer dasher = ReindeerBuilder.aReindeer()
 *     .withIdentifier("R-001")
 *     .withName("Dasher")
 *     .withSpeedRating(42.5)
 *     .build();
 * }</pre>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class ReindeerBuilder {

    private String identifier;
    private String name;
    private double speedRating = 0.0;
    private boolean leadReindeer = false;
    private boolean fitForDuty = true;

    private ReindeerBuilder() {
        // Use static factory method
    }

    /**
     * Creates a new builder instance.
     *
     * @return a new {@code ReindeerBuilder}
     */
    public static ReindeerBuilder aReindeer() {
        return new ReindeerBuilder();
    }

    /**
     * Sets the unique identifier.
     *
     * @param identifier the identifier to set
     * @return this builder for chaining
     */
    public ReindeerBuilder withIdentifier(String identifier) {
        this.identifier = identifier;
        return this;
    }

    /**
     * Sets the reindeer name.
     *
     * @param name the name to set
     * @return this builder for chaining
     */
    public ReindeerBuilder withName(String name) {
        this.name = name;
        return this;
    }

    /**
     * Sets the speed rating in miles per hour.
     *
     * @param speedRating the speed rating to set
     * @return this builder for chaining
     */
    public ReindeerBuilder withSpeedRating(double speedRating) {
        this.speedRating = speedRating;
        return this;
    }

    /**
     * Marks this reindeer as the lead reindeer.
     *
     * @return this builder for chaining
     */
    public ReindeerBuilder asLeadReindeer() {
        this.leadReindeer = true;
        return this;
    }

    /**
     * Marks this reindeer as not fit for duty.
     *
     * @return this builder for chaining
     */
    public ReindeerBuilder unfitForDuty() {
        this.fitForDuty = false;
        return this;
    }

    /**
     * Builds and returns the {@link Reindeer} instance.
     *
     * @return a new {@code Reindeer} instance
     * @throws ReindeerSchedulingException if validation fails
     */
    public Reindeer build() {
        try {
            return new ReindeerImpl(identifier, name, speedRating, leadReindeer, fitForDuty);
        } catch (IllegalArgumentException e) {
            throw new ReindeerSchedulingException("Failed to build reindeer: " + e.getMessage(), e);
        }
    }
}
