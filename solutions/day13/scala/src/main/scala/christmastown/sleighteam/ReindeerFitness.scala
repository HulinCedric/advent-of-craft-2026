package christmastown.sleighteam

import java.time.{Clock, Duration, LocalDateTime}

object ReindeerFitness:
  private val MaxFlightTime = Duration.ofHours(8)
  private val RestWindow = Duration.ofHours(24)

class ReindeerFitness(clock: Clock):
  import ReindeerFitness.*

  def canFly(reindeer: Reindeer): Boolean = reindeer.healthy && !needsRest(reindeer)

  private def needsRest(reindeer: Reindeer): Boolean =
    flightTimeInRestWindow(reindeer).compareTo(MaxFlightTime) > 0

  private def flightTimeInRestWindow(reindeer: Reindeer): Duration =
    val now = LocalDateTime.now(clock)
    val windowStart = now.minus(RestWindow)
    reindeer.flights
      .map(_.timeWithin(windowStart, now))
      .foldLeft(Duration.ZERO)(_ plus _)
