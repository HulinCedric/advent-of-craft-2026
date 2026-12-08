package xmastown.delivery

class Destination(private var city: String, private var distanceKm: Int, private var crossesSea: Boolean, private var crossesOcean: Boolean):

  def getCity: String = city

  def setCity(city: String): Unit = this.city = city

  def getDistanceKm: Int = distanceKm

  def setDistanceKm(distanceKm: Int): Unit = this.distanceKm = distanceKm

  def isCrossesSea: Boolean = crossesSea

  def setCrossesSea(crossesSea: Boolean): Unit = this.crossesSea = crossesSea

  def isCrossesOcean: Boolean = crossesOcean

  def setCrossesOcean(crossesOcean: Boolean): Unit = this.crossesOcean = crossesOcean

  def isNear: Boolean = distanceKm < 500

  override def equals(other: Any): Boolean =
    if this eq other.asInstanceOf[AnyRef] then return true
    if !other.isInstanceOf[Destination] then return false
    val that = other.asInstanceOf[Destination]
    distanceKm == that.distanceKm && crossesSea == that.crossesSea && crossesOcean == that.crossesOcean && city == that.city

  override def hashCode(): Int = java.util.Objects.hash(city, Int.box(distanceKm), Boolean.box(crossesSea), Boolean.box(crossesOcean))
