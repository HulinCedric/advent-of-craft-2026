package town.xmas.domain

data class WaterZone(
    val id: String,
    val name: String,
    val requestedLitres: Int,
    val priority: ZonePriority,
)
