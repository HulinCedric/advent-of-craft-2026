package christmastown.scheduling

/** Represents a reindeer in the Christmas Town sleigh scheduling system.
  *
  * This trait defines the contract for all reindeer entities that participate in the annual sleigh scheduling
  * operation.
  *
  * @author
  *   Christmas Town Engineering Team
  * @since 1.0.0
  * @see
  *   [[ReindeerImpl]], [[ReindeerFactory]]
  */
trait Reindeer:

  /** The unique identifier of this reindeer, never blank. */
  def identifier: String

  /** The name of this reindeer, never blank. */
  def name: String

  /** The speed rating of this reindeer in miles per hour, must be greater than zero. */
  def speedRating: Double

  /** Whether this reindeer is the lead reindeer (Rudolph). */
  def isLeadReindeer: Boolean

  /** Whether this reindeer is currently fit for duty. */
  def isFitForDuty: Boolean
