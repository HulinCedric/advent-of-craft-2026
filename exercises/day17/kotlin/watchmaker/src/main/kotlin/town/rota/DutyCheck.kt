package town.rota

import java.time.Instant

class DutyCheck(private val rota: Rota) {
    private val notes = mutableListOf<String>()

    fun signedIn(at: Instant, clerk: String) {
        rota.plannedAt(at)
            ?.takeIf { it != clerk }
            ?.let { notes += "$at $clerk took the desk, rota says $it" }
    }

    fun leftDesk(at: Instant) {
        rota.plannedAt(at)?.let { notes += "$at desk empty, rota says $it" }
    }

    fun remarks(): List<String> = notes.toList()
}
