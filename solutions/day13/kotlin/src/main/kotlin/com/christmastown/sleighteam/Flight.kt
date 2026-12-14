package com.christmastown.sleighteam

import java.time.Duration
import java.time.LocalDateTime

data class Flight(val start: LocalDateTime, val end: LocalDateTime) {
    fun timeWithin(from: LocalDateTime, to: LocalDateTime): Duration {
        val overlapStart = maxOf(start, from)
        val overlapEnd = minOf(end, to)
        return if (overlapEnd > overlapStart) Duration.between(overlapStart, overlapEnd) else Duration.ZERO
    }
}
