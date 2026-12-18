package town.archive

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import town.ControlRoom
import town.Station

private val CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss").withResolverStyle(ResolverStyle.STRICT)
private val CLERK = Regex("[A-Z][a-z]+")

internal fun stamp(day: LocalDate, time: String): Instant =
    day.atTime(LocalTime.parse(time, CLOCK)).toInstant(ZoneOffset.UTC)

data class Entry(val at: Instant, val action: String, val subject: String) {
    companion object {
        internal fun parse(day: LocalDate, line: String): Entry {
            val parts = line.trim().split(Regex("\\s+"))
            require(parts.size >= 2 && parts.size == (if (parts[1] == "OFF") 2 else 3)) {
                "Expected a time, command and operand (OFF has no operand): $line"
            }
            require(parts[1] != "SHIFT" || CLERK.matches(parts[2])) { "Expected a clerk's name, e.g. Ivy" }
            return Entry(stamp(day, parts[0]), parts[1], parts.getOrElse(2) { "" })
        }
    }
}

data class Report(val id: String, val station: Station, val events: List<Entry>, val observation: Instant) {
    fun run(): ControlRoom {
        val room = ControlRoom()
        var last = Instant.MIN
        events.forEach { event ->
            require(!event.at.isBefore(last) && !event.at.isAfter(observation)) {
                "$id: check event order and observation time"
            }
            room.accept(event.at, event.action, event.subject)
            last = event.at
        }
        return room
    }

    fun replay(): String = run().screen(observation).firstOrNull { it.station == station }?.label ?: "DARK"

    companion object {
        fun parse(line: String): Report {
            val fields = line.trim().split(Regex("\\s*\\|\\s*"))
            require(fields.size == 4) { "Expected date | station | events | observation" }
            val day = LocalDate.parse(fields[0])
            val events = fields[2].split(",").map { Entry.parse(day, it) }
            return Report(fields[0], Station.valueOf(fields[1]), events, stamp(day, fields[3]))
        }
    }
}
