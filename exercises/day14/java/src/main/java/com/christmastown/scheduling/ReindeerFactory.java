package com.christmastown.scheduling;

import java.util.List;

/**
 * Factory for creating {@link Reindeer} instances.
 * <p>
 * Centralizes reindeer creation logic for the Christmas Town domain.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public final class ReindeerFactory {

    private ReindeerFactory() {
        // Utility class, prevent instantiation
    }

    /**
     * Creates the full standard team of nine reindeer.
     *
     * @return an unmodifiable list of nine {@code Reindeer} instances
     */
    public static List<Reindeer> createStandardTeam() {
        return List.of(
                create("Rudolph", 55.0, true),
                create("Dasher", 42.5, false),
                create("Dancer", 41.0, false),
                create("Prancer", 43.2, false),
                create("Vixen", 39.8, false),
                create("Comet", 44.1, false),
                create("Cupid", 40.5, false),
                create("Donner", 42.0, false),
                create("Blitzen", 41.7, false));
    }

    private static Reindeer create(String name, double speed, boolean isLead) {
        ReindeerBuilder builder = ReindeerBuilder.aReindeer()
                .withIdentifier("R-" + name)
                .withName(name)
                .withSpeedRating(speed);
        if (isLead) {
            builder.asLeadReindeer();
        }
        return builder.build();
    }
}
