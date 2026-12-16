package town.intake

import town.history.IncidentBook
import town.history.Level
import town.registry.StationRegistry

class Receiver(private val book: IncidentBook, registry: StationRegistry) {
    private val contacts = ContactLog(registry)

    fun receive(signal: Signal) {
        val station = signal.station
        when (signal.kind) {
            Signal.Kind.WATCH -> if (contacts.record(signal)) book.report(station, Level.YELLOW, signal.at)
            Signal.Kind.TRIP -> {
                contacts.reset(station)
                book.report(station, Level.RED, signal.at)
            }
            Signal.Kind.CLEAR -> {
                contacts.reset(station)
                book.close(station, signal.at)
            }
        }
    }
}
