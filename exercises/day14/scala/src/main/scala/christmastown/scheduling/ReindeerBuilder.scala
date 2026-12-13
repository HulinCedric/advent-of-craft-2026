package christmastown.scheduling

/** Fluent builder for constructing [[Reindeer]] instances.
  *
  * Provides a type-safe, immutable construction path for reindeer entities with sensible defaults and validation.
  *
  * {{{
  * val dasher = ReindeerBuilder.aReindeer()
  *   .withIdentifier("R-001")
  *   .withName("Dasher")
  *   .withSpeedRating(42.5)
  *   .build()
  * }}}
  */
class ReindeerBuilder private ():

  private var identifier: String = null
  private var name: String = null
  private var speedRating: Double = 0.0
  private var leadReindeer: Boolean = false
  private var fitForDuty: Boolean = true

  /** Sets the unique identifier. */
  def withIdentifier(identifier: String): ReindeerBuilder =
    this.identifier = identifier
    this

  /** Sets the reindeer name. */
  def withName(name: String): ReindeerBuilder =
    this.name = name
    this

  /** Sets the speed rating in miles per hour. */
  def withSpeedRating(speedRating: Double): ReindeerBuilder =
    this.speedRating = speedRating
    this

  /** Marks this reindeer as the lead reindeer. */
  def asLeadReindeer(): ReindeerBuilder =
    this.leadReindeer = true
    this

  /** Marks this reindeer as not fit for duty. */
  def unfitForDuty(): ReindeerBuilder =
    this.fitForDuty = false
    this

  /** Builds and returns the [[Reindeer]] instance.
    *
    * @throws ReindeerSchedulingException
    *   if validation fails
    */
  def build(): Reindeer =
    try ReindeerImpl(identifier, name, speedRating, leadReindeer, fitForDuty)
    catch
      case e: IllegalArgumentException =>
        throw ReindeerSchedulingException(s"Failed to build reindeer: ${e.getMessage}", e)

object ReindeerBuilder:

  /** Creates a new builder instance. */
  def aReindeer(): ReindeerBuilder = new ReindeerBuilder()
