package christmastown.scheduling

import java.util.logging.Logger

/** High-level service orchestrating the reindeer scheduling operation.
  *
  * Coordinates the various scheduling components (factory, calculator, assigner) to produce a final sleigh
  * formation.
  */
class ReindeerSchedulerService(
    positionAssigner: SleighPositionAssigner,
    // Nobody listens to these events yet, kept in case we need it.
    eventPublisher: SchedulingEventPublisher
):

  require(positionAssigner != null, "PositionAssigner must not be null")

  private val logger = Logger.getLogger(classOf[ReindeerSchedulerService].getName)

  /** Constructs the service with default components. */
  def this() = this(DefaultSleighPositionAssigner(), SchedulingEventPublisher())

  /** Schedules the standard team of nine reindeer. */
  def scheduleStandardTeam(): SchedulingResult =
    logger.info("Scheduling standard reindeer team...")
    val team = ReindeerFactory.createStandardTeam()
    doSchedule(team)

  /** Schedules a custom list of reindeer. */
  def scheduleTeam(reindeer: Seq[Reindeer]): SchedulingResult =
    logger.info(s"Scheduling custom team of size: ${if reindeer != null then reindeer.size else 0}")
    doSchedule(reindeer)

  private def doSchedule(reindeer: Seq[Reindeer]): SchedulingResult =
    try
      val formation = positionAssigner.assignPositions(reindeer)
      val result = SchedulingResult.success(formation)
      eventPublisher.publish(SchedulingEvent(EventType.Success, formation))
      logger.info(s"Scheduling completed successfully. Formation size: ${formation.size}")
      result
    catch
      case e: ReindeerSchedulingException =>
        logger.warning(s"Scheduling failed: ${e.getMessage}")
        eventPublisher.publish(SchedulingEvent(EventType.Failed, null))
        SchedulingResult.failure(e.getMessage)
