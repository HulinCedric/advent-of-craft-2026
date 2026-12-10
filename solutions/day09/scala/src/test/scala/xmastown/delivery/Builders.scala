package xmastown.delivery

final class GiftBuilder private (isDigital: Boolean):
  private var weightInGrams = 1200

  def weighing(grams: Int): GiftBuilder =
    weightInGrams = grams
    this

  def build: Gift = Gift("G001", "Gift", weightInGrams, isDigital)

object GiftBuilder:
  def aParcel: GiftBuilder = GiftBuilder(isDigital = false)
  def aDigitalGift: GiftBuilder = GiftBuilder(isDigital = true)

final class DestinationBuilder:
  private var distanceKm = 120
  private var crossesSea = false
  private var crossesOcean = false

  def at(distanceKm: Int): DestinationBuilder =
    this.distanceKm = distanceKm
    this

  def acrossTheSea: DestinationBuilder =
    crossesSea = true
    this

  def acrossTheOcean: DestinationBuilder =
    crossesOcean = true
    this

  def build: Destination = Destination("City", distanceKm, crossesSea, crossesOcean)

object DestinationBuilder:
  def aDestination: DestinationBuilder = DestinationBuilder()
