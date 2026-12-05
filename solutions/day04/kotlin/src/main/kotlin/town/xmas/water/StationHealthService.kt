package town.xmas.water

class StationHealthService(private val repository: StationRepository) {
    fun getHealthReport(): List<StationHealth> {
        val stations = repository.getAll()
        val measurements = repository.getLatestMeasurements(stations.map { it.id })
        return stations.map { station ->
            val latest = measurements[station.id]
            StationHealth(station.name, latest?.pressure ?: 0.0, latest?.recordedAt)
        }
    }
}
