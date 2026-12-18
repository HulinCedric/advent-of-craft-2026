package town.registry

import town.Station

class Topology(registry: StationRegistry) {
    private val suppliers: Map<Station, Station> = registry.all()
        .mapNotNull { profile -> profile.feeds?.let { customer -> customer to profile.station } }
        .toMap()

    fun supplierOf(station: Station): Station? = suppliers[station]
}
