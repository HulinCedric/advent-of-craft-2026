package town.history

import java.time.Instant
import town.Station

class Alarm internal constructor(val station: Station, level: Level, val openedAt: Instant) {
    var level: Level = level
        private set
    var redSince: Instant? = openedAt.takeIf { level == Level.RED }
        private set
    var signature: Signature? = null
        private set
    var closedAt: Instant? = null
        private set

    internal fun raise(incoming: Level, at: Instant) {
        if (level == Level.YELLOW && incoming == Level.RED) {
            level = Level.RED
            redSince = at
            signature = null
        }
    }

    internal fun sign(signature: Signature) {
        this.signature = signature
    }

    internal fun close(at: Instant) {
        closedAt = at
    }

    val isOpen: Boolean get() = closedAt == null

    fun isSigned(now: Instant): Boolean = signature?.holds(now) ?: false

    fun neverSigned(): Boolean = signature == null
}
