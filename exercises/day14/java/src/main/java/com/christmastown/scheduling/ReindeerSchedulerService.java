package com.christmastown.scheduling;

import java.util.List;
import java.util.logging.Logger;

/**
 * High-level service orchestrating the reindeer scheduling operation.
 * <p>
 * Coordinates the various scheduling components (factory, calculator,
 * assigner) to produce a final sleigh formation.
 * </p>
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
public class ReindeerSchedulerService {

    private static final Logger LOGGER = Logger.getLogger(ReindeerSchedulerService.class.getName());

    private final SleighPositionAssigner positionAssigner;
    // Nobody listens to these events yet, kept in case we need it.
    private final SchedulingEventPublisher eventPublisher;

    /**
     * Constructs the service with default components.
     */
    public ReindeerSchedulerService() {
        this(new DefaultSleighPositionAssigner(), new SchedulingEventPublisher());
    }

    /**
     * Constructs the service with custom components.
     *
     * @param positionAssigner the assigner to use
     * @param eventPublisher   the event publisher
     */
    public ReindeerSchedulerService(SleighPositionAssigner positionAssigner,
                                    SchedulingEventPublisher eventPublisher) {
        if (positionAssigner == null) {
            throw new IllegalArgumentException("PositionAssigner must not be null");
        }
        this.positionAssigner = positionAssigner;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Schedules the standard team of nine reindeer.
     *
     * @return the scheduling result
     */
    public SchedulingResult scheduleStandardTeam() {
        LOGGER.info("Scheduling standard reindeer team...");
        List<Reindeer> team = ReindeerFactory.createStandardTeam();
        return doSchedule(team);
    }

    /**
     * Schedules a custom list of reindeer.
     *
     * @param reindeer the reindeer to schedule
     * @return the scheduling result
     */
    public SchedulingResult scheduleTeam(List<Reindeer> reindeer) {
        LOGGER.info("Scheduling custom team of size: " + (reindeer != null ? reindeer.size() : 0));
        return doSchedule(reindeer);
    }

    private SchedulingResult doSchedule(List<Reindeer> reindeer) {
        try {
            List<Reindeer> formation = positionAssigner.assignPositions(reindeer);
            SchedulingResult result = SchedulingResult.success(formation);
            eventPublisher.publish(new SchedulingEvent(SchedulingEvent.EventType.SUCCESS, formation));
            LOGGER.info("Scheduling completed successfully. Formation size: " + formation.size());
            return result;
        } catch (ReindeerSchedulingException e) {
            LOGGER.warning("Scheduling failed: " + e.getMessage());
            eventPublisher.publish(new SchedulingEvent(SchedulingEvent.EventType.FAILED, null));
            return SchedulingResult.failure(e.getMessage());
        }
    }
}
