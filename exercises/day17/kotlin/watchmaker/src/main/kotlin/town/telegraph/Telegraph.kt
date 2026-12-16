package town.telegraph

import java.time.Instant
import town.history.Alarm
import town.registry.Settings
import town.registry.StationRegistry

data class Ticket(val line: String, val code: String, val level: String, val at: Instant) {
    fun punch(): String = "$line/$code/${level.first()}/${at.epochSecond}"
}

class TicketPrinter {
    private val punched = mutableListOf<String>()

    internal fun print(ticket: Ticket) {
        punched += ticket.punch()
    }

    fun tape(): List<String> = punched.toList()
}

class Telegraph(settings: Settings, private val registry: StationRegistry) {
    private val enabled = settings.flag("telegraph.enabled")
    private val line = settings.text("telegraph.line")
    val printer = TicketPrinter()

    fun send(alarm: Alarm) {
        if (!enabled) return
        val code = registry.profile(alarm.station).code
        printer.print(Ticket(line, code, alarm.level.name, alarm.openedAt))
    }
}
