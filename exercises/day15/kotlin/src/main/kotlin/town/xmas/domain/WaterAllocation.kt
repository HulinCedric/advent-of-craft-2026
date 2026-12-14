package town.xmas.domain

data class WaterAllocation(
    val zoneId: String,
    val zoneName: String,
    val litres: Int,
    val priority: ZonePriority,
)
