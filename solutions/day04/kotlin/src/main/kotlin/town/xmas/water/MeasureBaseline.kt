package town.xmas.water

import com.sun.management.ThreadMXBean
import java.lang.management.ManagementFactory
import kotlin.time.measureTime

fun main(args: Array<String>) {
    val stationCount = args.firstOrNull()?.toInt() ?: 100
    val repository = FakeStationRepository(createScenario(stationCount), latencyMillis = 2)
    val service = StationHealthService(repository)
    val memory = ManagementFactory.getPlatformMXBean(ThreadMXBean::class.java)
        ?.takeIf { it.isThreadAllocatedMemoryEnabled }
    val allocations = mutableListOf<Long>()
    val durations = List(10) {
        repository.resetCounters()
        val before = memory?.currentThreadAllocatedBytes
        val duration = measureTime { service.getHealthReport() }
        if (before != null) allocations += memory.currentThreadAllocatedBytes - before
        duration
    }.sorted()

    println("Stations: $stationCount")
    println("Median duration: ${(durations[4] + durations[5]) / 2}")
    if (allocations.isNotEmpty()) {
        allocations.sort()
        println("Median allocated bytes: ${(allocations[4] + allocations[5]) / 2}")
    }
    println("Repository calls: ${repository.getAllCalls}")
    println("Single measurement calls: ${repository.singleMeasurementCalls}")
    println("Batch measurement calls: ${repository.batchMeasurementCalls}")
}
