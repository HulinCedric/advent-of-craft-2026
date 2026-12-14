package christmastown.sleighteam

import StableTime.{FixedClock, Now}

class TeamPlannerSuite extends munit.FunSuite:
  private val planner = TeamPlanner(ReindeerFitness(FixedClock))

  private def healthyStable(size: Int) = (1 to size).map(i => Reindeer(s"Reindeer $i", healthy = true)).toList

  test("harnesses nine reindeer"):
    assertEquals(planner.harness(healthyStable(10)).size, 9)

  test("leaves a sick reindeer in the stable"):
    val comet = Reindeer("Comet", healthy = false)
    val team = planner.harness(comet :: healthyStable(9))

    assert(!team.contains(comet))
    assertEquals(team.size, 9)

  test("leaves a tired reindeer in the stable"):
    val yesterdaysTestTour = Flight(Now.minusHours(20), Now.minusHours(11))
    val dasher = Reindeer("Dasher", healthy = true, List(yesterdaysTestTour))
    val team = planner.harness(dasher :: healthyStable(9))

    assert(!team.contains(dasher))
    assertEquals(team.size, 9)

  test("refuses to leave with fewer than nine"):
    intercept[IllegalStateException](planner.harness(healthyStable(8)))
