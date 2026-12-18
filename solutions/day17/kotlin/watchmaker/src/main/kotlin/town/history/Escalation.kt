package town.history

import java.time.Duration
import java.time.Instant

class Escalation(private val patience: Duration) {
    fun due(alarm: Alarm, now: Instant): Boolean {
        if (alarm.level != Level.RED || !alarm.neverSigned()) return false
        return alarm.redSince?.let { now.isAfter(it.plus(patience)) } ?: false
    }
}
