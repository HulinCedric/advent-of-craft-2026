package com.christmastown.sleighteam

import java.time.Clock
import java.time.LocalDateTime
import java.time.ZoneOffset

val NOW: LocalDateTime = LocalDateTime.of(2026, 12, 13, 18, 0)
val CLOCK: Clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
