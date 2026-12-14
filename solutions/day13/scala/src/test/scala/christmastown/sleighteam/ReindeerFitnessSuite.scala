package christmastown.sleighteam

import StableTime.{FixedClock, Now}

class ReindeerFitnessSuite extends munit.FunSuite:
  private val fitness = ReindeerFitness(FixedClock)

  private def dasherFlying(flights: Flight*) = Reindeer("Dasher", healthy = true, flights.toList)

  test("a healthy reindeer can fly"):
    assert(fitness.canFly(Reindeer("Dasher", healthy = true)))

  test("a sick reindeer cannot fly"):
    assert(!fitness.canFly(Reindeer("Comet", healthy = false)))

  test("a reindeer that flew exactly 8 hours can fly"):
    assert(fitness.canFly(dasherFlying(Flight(Now.minusHours(10), Now.minusHours(2)))))

  test("a reindeer that flew more than 8 hours must rest"):
    assert(!fitness.canFly(dasherFlying(Flight(Now.minusHours(11), Now.minusHours(2)))))

  test("minutes add up across flights"):
    val longTour = Flight(Now.minusHours(12), Now.minusHours(12).plusMinutes(470))
    val shortHop = Flight(Now.minusHours(2), Now.minusHours(2).plusMinutes(50))

    assert(!fitness.canFly(dasherFlying(longTour, shortHop)))

  test("only the part of a flight inside the last 24 hours counts"):
    val lateLastNight = Flight(Now.minusHours(26), Now.minusHours(23))
    val thisMorning = Flight(Now.minusHours(10), Now.minusHours(10).plusMinutes(450))

    assert(!fitness.canFly(dasherFlying(lateLastNight, thisMorning)))

  test("a flight that ended more than 24 hours ago does not count"):
    assert(fitness.canFly(dasherFlying(Flight(Now.minusHours(40), Now.minusHours(30)))))
