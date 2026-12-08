package xmastown.delivery

class Destination(city: String, distanceKm: Int, crossesSea: Boolean, crossesOcean: Boolean) {

    var city: String = city
    var distanceKm: Int = distanceKm
    var crossesSea: Boolean = crossesSea
    var crossesOcean: Boolean = crossesOcean

    fun isNear(): Boolean {
        return distanceKm < 500
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Destination) return false
        return distanceKm == other.distanceKm && crossesSea == other.crossesSea
                && crossesOcean == other.crossesOcean && city == other.city
    }

    override fun hashCode(): Int {
        var result = city.hashCode()
        result = 31 * result + distanceKm
        result = 31 * result + crossesSea.hashCode()
        result = 31 * result + crossesOcean.hashCode()
        return result
    }
}
