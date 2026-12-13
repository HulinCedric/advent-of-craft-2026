package christmastown.scheduling

/** Default speed calculator that uses the reindeer's base speed rating. */
class AbsoluteSpeedCalculator private () extends SpeedCalculator:

  override def calculateEffectiveSpeed(reindeer: Reindeer): Double = reindeer.speedRating

object AbsoluteSpeedCalculator:

  private val Instance = new AbsoluteSpeedCalculator()

  /** Returns the singleton instance. */
  def getInstance: AbsoluteSpeedCalculator = Instance
