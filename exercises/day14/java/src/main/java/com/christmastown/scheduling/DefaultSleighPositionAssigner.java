package com.christmastown.scheduling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link SleighPositionAssigner}.
 * <p>
 * Assigns positions based on speed rating (fastest first), with the
 * lead reindeer (Rudolph) always in position 0.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class DefaultSleighPositionAssigner implements SleighPositionAssigner {

    private static final int MIN_TEAM_SIZE = 2;
    private static final int MAX_TEAM_SIZE = 9;

    private final SpeedCalculator speedCalculator;

    /**
     * Constructs with the default absolute speed calculator.
     */
    public DefaultSleighPositionAssigner() {
        this(AbsoluteSpeedCalculator.getInstance());
    }

    /**
     * Constructs with a custom speed calculator.
     *
     * @param speedCalculator the calculator to use
     */
    public DefaultSleighPositionAssigner(SpeedCalculator speedCalculator) {
        if (speedCalculator == null) {
            throw new IllegalArgumentException("SpeedCalculator must not be null");
        }
        this.speedCalculator = speedCalculator;
    }

    @Override
    public List<Reindeer> assignPositions(List<Reindeer> reindeer) {
        if (reindeer == null) {
            throw new SleighCapacityException("Reindeer list must not be null");
        }
        if (reindeer.size() < MIN_TEAM_SIZE || reindeer.size() > MAX_TEAM_SIZE) {
            throw new SleighCapacityException(
                    "Team size must be between " + MIN_TEAM_SIZE + " and " + MAX_TEAM_SIZE
                    + ", got: " + reindeer.size());
        }

        List<Reindeer> fitReindeer = reindeer.stream()
                .filter(Reindeer::isFitForDuty)
                .collect(Collectors.toList());

        if (fitReindeer.size() < MIN_TEAM_SIZE) {
            throw new SleighCapacityException(
                    "Not enough fit reindeer for duty, got: " + fitReindeer.size());
        }

        List<Reindeer> sorted = new ArrayList<>(fitReindeer);
        sorted.sort(speedCalculator.toComparator());

        List<Reindeer> result = new ArrayList<>();
        Reindeer lead = sorted.stream()
                .filter(Reindeer::isLeadReindeer)
                .findFirst()
                .orElse(sorted.get(0));

        result.add(lead);
        for (Reindeer r : sorted) {
            if (!r.equals(lead) && result.size() < MAX_TEAM_SIZE) {
                result.add(r);
            }
        }

        return Collections.unmodifiableList(result);
    }
}
