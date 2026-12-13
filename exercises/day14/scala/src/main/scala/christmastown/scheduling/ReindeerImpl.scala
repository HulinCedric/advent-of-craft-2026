package christmastown.scheduling

import java.util.Locale

/** Default implementation of the [[Reindeer]] trait.
  *
  * Encapsulates the state of a single reindeer entity within the Christmas Town scheduling domain.
  *
  * @throws IllegalArgumentException
  *   if any parameter is invalid
  */
class ReindeerImpl(
    val identifier: String,
    val name: String,
    val speedRating: Double,
    val isLeadReindeer: Boolean,
    val isFitForDuty: Boolean
) extends Reindeer:

  require(identifier != null && identifier.trim.nonEmpty, "Reindeer identifier must not be null or blank")
  require(name != null && name.trim.nonEmpty, "Reindeer name must not be null or blank")
  require(speedRating > 0, s"Speed rating must be positive, got: $speedRating")

  override def toString: String =
    String.format(
      Locale.ROOT,
      "Reindeer[id=%s, name=%s, speed=%.1f, lead=%b, fit=%b]",
      identifier,
      name,
      speedRating,
      isLeadReindeer,
      isFitForDuty
    )

  override def equals(other: Any): Boolean = other match
    case that: ReindeerImpl => (this eq that) || identifier == that.identifier
    case _                  => false

  override def hashCode: Int = identifier.hashCode
