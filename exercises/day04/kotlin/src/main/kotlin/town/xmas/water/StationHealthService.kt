package town.xmas.water

class StationHealthService(private val repository: StationRepository) {
    fun getHealthReport(): List<StationHealth> = repository.getAll().map { station ->
        val latest = repository.getLatestMeasurement(station.id)
        StationHealth(station.name, latest?.pressure ?: 0.0, latest?.recordedAt)
    }
}
