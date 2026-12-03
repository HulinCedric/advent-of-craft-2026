package town.xmas.water

import java.util.UUID

interface StationRepository {
    fun getAll(): List<Station>
    fun getLatestMeasurement(stationId: UUID): Measurement?
    fun getLatestMeasurements(stationIds: Collection<UUID>): Map<UUID, Measurement>
}

class FakeStationRepository(private val scenario: Scenario, private val latencyMillis: Long = 0) : StationRepository {
    var getAllCalls = 0
        private set
    var singleMeasurementCalls = 0
        private set
    var batchMeasurementCalls = 0
        private set

    override fun getAll(): List<Station> {
        getAllCalls++
        pause()
        return scenario.stations
    }

    override fun getLatestMeasurement(stationId: UUID): Measurement? {
        singleMeasurementCalls++
        pause()
        return scenario.measurements[stationId]
    }

    override fun getLatestMeasurements(stationIds: Collection<UUID>): Map<UUID, Measurement> {
        batchMeasurementCalls++
        pause()
        return buildMap {
            for (id in stationIds) scenario.measurements[id]?.let { put(id, it) }
        }
    }

    fun resetCounters() {
        getAllCalls = 0
        singleMeasurementCalls = 0
        batchMeasurementCalls = 0
    }

    private fun pause() {
        if (latencyMillis > 0) Thread.sleep(latencyMillis)
    }
}
