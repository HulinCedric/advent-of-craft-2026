package christmastown.sleighteam

import java.time.{Duration, LocalDateTime}

case class Flight(start: LocalDateTime, end: LocalDateTime):
  def timeWithin(from: LocalDateTime, to: LocalDateTime): Duration =
    val overlapStart = if start.isAfter(from) then start else from
    val overlapEnd = if end.isBefore(to) then end else to
    if overlapEnd.isAfter(overlapStart) then Duration.between(overlapStart, overlapEnd) else Duration.ZERO

case class Reindeer(name: String, healthy: Boolean, flights: List[Flight] = Nil)
