package town.history

import java.time.Duration
import java.time.Instant

data class Signature(val at: Instant, val hold: Duration) {
    val until: Instant get() = at.plus(hold)

    internal fun holds(now: Instant): Boolean = !now.isAfter(until)

    companion object {
        val STANDARD_HOLD: Duration = Duration.ofMinutes(15)
    }
}
