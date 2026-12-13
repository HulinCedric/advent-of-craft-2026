package christmastown.scheduling

import scala.collection.mutable.ListBuffer

/** Default implementation of [[SleighPositionAssigner]].
  *
  * Assigns positions based on speed rating (fastest first), with the lead reindeer (Rudolph) always in position 0.
  */
class DefaultSleighPositionAssigner(speedCalculator: SpeedCalculator) extends SleighPositionAssigner:

  require(speedCalculator != null, "SpeedCalculator must not be null")

  /** Constructs with the default absolute speed calculator. */
  def this() = this(AbsoluteSpeedCalculator.getInstance)

  import DefaultSleighPositionAssigner.{MaxTeamSize, MinTeamSize}

  override def assignPositions(reindeer: Seq[Reindeer]): Seq[Reindeer] =
    if reindeer == null then throw SleighCapacityException("Reindeer list must not be null")
    if reindeer.size < MinTeamSize || reindeer.size > MaxTeamSize then
      throw SleighCapacityException(
        s"Team size must be between $MinTeamSize and $MaxTeamSize, got: ${reindeer.size}"
      )

    val fitReindeer = reindeer.filter(_.isFitForDuty)

    if fitReindeer.size < MinTeamSize then
      throw SleighCapacityException(s"Not enough fit reindeer for duty, got: ${fitReindeer.size}")

    val sorted = fitReindeer.sorted(using speedCalculator.toOrdering)

    val result = ListBuffer.empty[Reindeer]
    val lead = sorted.find(_.isLeadReindeer).getOrElse(sorted.head)

    result += lead
    for r <- sorted do
      if r != lead && result.size < MaxTeamSize then result += r

    result.toVector

object DefaultSleighPositionAssigner:
  private val MinTeamSize = 2
  private val MaxTeamSize = 9
