package christmastown.scheduling

/** Immutable result wrapper for scheduling operations.
  *
  * Encapsulates the outcome of a scheduling attempt, including success/failure status and the resulting formation.
  */
final class SchedulingResult private (
    /** `true` if scheduling succeeded. */
    val isSuccess: Boolean,
    /** The sleigh formation (empty on failure). */
    val formation: Seq[Reindeer],
    /** The error message, or `null` on success. */
    val errorMessage: String
):

  /** Returns the formation or throws if this result represents a failure.
    *
    * @throws ReindeerSchedulingException
    *   if this result is a failure
    */
  def getFormationOrThrow: Seq[Reindeer] =
    if !isSuccess then throw ReindeerSchedulingException(s"Scheduling failed: $errorMessage")
    formation

  override def toString: String =
    if isSuccess then s"SchedulingResult[SUCCESS, formation=${formation.size} reindeer]"
    else s"SchedulingResult[FAILED, error=$errorMessage]"

object SchedulingResult:

  /** Creates a successful result. */
  def success(formation: Seq[Reindeer]): SchedulingResult = new SchedulingResult(true, formation.toVector, null)

  /** Creates a failed result. */
  def failure(errorMessage: String): SchedulingResult = new SchedulingResult(false, Vector.empty, errorMessage)
