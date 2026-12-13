package com.christmastown.scheduling

import java.util.logging.Logger

/**
 * High-level service orchestrating the reindeer scheduling operation.
 *
 * Coordinates the various scheduling components (factory, calculator,
 * assigner) to produce a final sleigh formation.
 *
 * @author Christmas Town Engineering Team
 * @since 1.0.0
 */
class ReindeerSchedulerService(
    positionAssigner: SleighPositionAssigner?,
    // Nobody listens to these events yet, kept in case we need it.
    private val eventPublisher: SchedulingEventPublisher,
) {

    private val positionAssigner: SleighPositionAssigner =
        positionAssigner ?: throw IllegalArgumentException("PositionAssigner must not be null")

    /** Constructs the service with default components. */
    constructor() : this(DefaultSleighPositionAssigner(), SchedulingEventPublisher())

    /** Schedules the standard team of nine reindeer. */
    fun scheduleStandardTeam(): SchedulingResult {
        LOGGER.info("Scheduling standard reindeer team...")
        val team = ReindeerFactory.createStandardTeam()
        return doSchedule(team)
    }

    /** Schedules a custom list of reindeer. */
    fun scheduleTeam(reindeer: List<Reindeer>?): SchedulingResult {
        LOGGER.info("Scheduling custom team of size: ${reindeer?.size ?: 0}")
        return doSchedule(reindeer)
    }

    private fun doSchedule(reindeer: List<Reindeer>?): SchedulingResult =
        try {
            val formation = positionAssigner.assignPositions(reindeer)
            val result = SchedulingResult.success(formation)
            eventPublisher.publish(SchedulingEvent(SchedulingEvent.EventType.SUCCESS, formation))
            LOGGER.info("Scheduling completed successfully. Formation size: ${formation.size}")
            result
        } catch (e: ReindeerSchedulingException) {
            LOGGER.warning("Scheduling failed: ${e.message}")
            eventPublisher.publish(SchedulingEvent(SchedulingEvent.EventType.FAILED, null))
            SchedulingResult.failure(e.message ?: "")
        }

    private companion object {
        val LOGGER: Logger = Logger.getLogger(ReindeerSchedulerService::class.java.name)
    }
}
