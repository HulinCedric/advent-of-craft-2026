package town.dispatch

import java.time.Instant

typealias Command = (at: Instant, operand: String) -> Unit

class Switchboard {
    private val lines = linkedMapOf<String, Command>()

    fun on(name: String, command: Command): Switchboard {
        check(lines.putIfAbsent(name, command) == null) { "Two commands named $name" }
        return this
    }

    fun route(at: Instant, name: String, operand: String) {
        val command = requireNotNull(lines[name]) { "Unknown command $name, expected one of ${names()}" }
        command(at, operand)
    }

    fun names(): Set<String> = lines.keys
}
