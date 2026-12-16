package town.rota

import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset

internal data class RotaLine(val from: LocalTime, val to: LocalTime, val clerk: String) {
    fun covers(time: LocalTime): Boolean =
        if (from.isBefore(to)) !time.isBefore(from) && time.isBefore(to)
        else !time.isBefore(from) || time.isBefore(to)
}

class Rota private constructor(private val lines: List<RotaLine>) {
    fun plannedAt(at: Instant): String? {
        val time = at.atOffset(ZoneOffset.UTC).toLocalTime()
        return lines.firstOrNull { it.covers(time) }?.clerk
    }

    companion object {
        fun load(resource: String): Rota {
            val stream = Rota::class.java.getResourceAsStream(resource) ?: return Rota(emptyList())
            val lines = stream.bufferedReader().useLines { rows ->
                rows.filterNot { it.isBlank() || it.startsWith("#") }
                    .map { it.trim().split(Regex("\\s+")) }
                    .map { RotaLine(LocalTime.parse(it[0]), LocalTime.parse(it[1]), it[2]) }
                    .toList()
            }
            return Rota(lines)
        }
    }
}
