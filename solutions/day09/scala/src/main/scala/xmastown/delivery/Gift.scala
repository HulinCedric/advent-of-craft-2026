package xmastown.delivery

final case class Gift(id: String, name: String, weightInGrams: Int, isDigital: Boolean):

  def fitsAClassicSleigh: Boolean = weightInGrams <= Gift.ClassicSleighWeightLimitInGrams

  def fitsADrone: Boolean = !isDigital && weightInGrams < Gift.DroneWeightLimitInGrams

object Gift:
  val ClassicSleighWeightLimitInGrams = 30_000
  val DroneWeightLimitInGrams = 1_000
