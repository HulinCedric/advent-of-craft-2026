package christmastown.sleighteam

import java.time.{Clock, LocalDateTime, ZoneOffset}

object StableTime:
  val Now: LocalDateTime = LocalDateTime.of(2026, 12, 13, 18, 0)
  val FixedClock: Clock = Clock.fixed(Now.toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
