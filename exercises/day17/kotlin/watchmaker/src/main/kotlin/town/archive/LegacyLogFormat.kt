package town.archive

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import town.registry.StationRegistry

class LegacyLogFormat(private val registry: StationRegistry, private val century: Int) {
    fun convert(notebook: List<String>, station: String, observation: String): String {
        var day: LocalDate? = null
        val events = notebook.map { line ->
            val cells = line.trim().split(Regex("\\s+"))
            require(cells.size >= 3) { "Unreadable notebook line: $line" }
            day = date(cells[0])
            "${cells[1]} ${command(cells[2], cells.getOrElse(3) { "" })}"
        }
        requireNotNull(day) { "Empty notebook page" }
        return "$day | $station | ${events.joinToString(", ")} | $observation"
    }

    private fun date(cell: String): LocalDate {
        val parsed = LocalDate.parse(cell, NOTEBOOK)
        return parsed.withYear(century * 100 + parsed.year % 100)
    }

    private fun command(code: String, operand: String): String = when (code) {
        "IN" -> "SHIFT $operand"
        "OUT" -> "OFF"
        "SIG" -> "ACK ${station(operand)}"
        "PERMIT" -> "WORK ${station(operand)}"
        "DONE" -> "END ${station(operand)}"
        else -> wire(code)
    }

    private fun wire(code: String): String {
        val parts = code.split("-")
        require(parts.size == 2) { "Unknown notebook code $code" }
        val kind = when (parts[1]) {
            "W" -> "WATCH"
            "T" -> "TRIP"
            "C" -> "CLEAR"
            else -> throw IllegalArgumentException("Unknown signal ${parts[1]}")
        }
        return "$kind ${station(parts[0])}"
    }

    private fun station(code: String): String =
        registry.byCode(code)?.name ?: throw IllegalArgumentException("Unknown station code $code")

    private companion object {
        val NOTEBOOK: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yy")
    }
}
