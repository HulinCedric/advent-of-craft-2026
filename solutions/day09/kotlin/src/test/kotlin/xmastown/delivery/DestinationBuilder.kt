package xmastown.delivery

class DestinationBuilder {

    private var distanceKm = 120
    private var crossesSea = false
    private var crossesOcean = false

    fun at(distanceKm: Int) = apply { this.distanceKm = distanceKm }

    fun acrossTheSea() = apply { crossesSea = true }

    fun acrossTheOcean() = apply { crossesOcean = true }

    fun build() = Destination("City", distanceKm, crossesSea, crossesOcean)

    companion object {
        fun aDestination() = DestinationBuilder()
    }
}
