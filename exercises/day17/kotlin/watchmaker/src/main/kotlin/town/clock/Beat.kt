package town.clock

import java.time.Duration
import java.time.Instant

data class Beat(val period: Duration) {
    init {
        require(!period.isNegative && !period.isZero && period.toSeconds() * 1000 == period.toMillis()) {
            "The beat must be a whole number of seconds: $period"
        }
    }

    fun atOrBefore(at: Instant): Instant {
        val seconds = at.epochSecond
        return Instant.ofEpochSecond(seconds - Math.floorMod(seconds, period.toSeconds()))
    }

    fun before(at: Instant): Instant {
        val mark = atOrBefore(at)
        return if (mark == at) mark.minus(period) else mark
    }
}
