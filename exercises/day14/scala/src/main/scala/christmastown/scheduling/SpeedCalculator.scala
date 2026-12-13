package christmastown.scheduling

/** Strategy for calculating the effective speed of a reindeer.
  *
  * Different scheduling scenarios may require different speed calculation approaches (e.g., accounting for wind,
  * altitude, or gift load).
  */
trait SpeedCalculator:

  /** Calculates the effective speed for the given reindeer. */
  def calculateEffectiveSpeed(reindeer: Reindeer): Double

  /** Creates an ordering of reindeer by effective speed, fastest first. */
  def toOrdering: Ordering[Reindeer] =
    (a: Reindeer, b: Reindeer) => java.lang.Double.compare(calculateEffectiveSpeed(b), calculateEffectiveSpeed(a))
