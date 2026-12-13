package christmastown.scheduling

class DefaultSleighPositionAssignerSuite extends munit.FunSuite:

  private val assigner = DefaultSleighPositionAssigner()

  private def reindeer(name: String, speed: Double): Reindeer = ReindeerImpl(s"R-$name", name, speed, false, true)
  private def rudolph(speed: Double): Reindeer = ReindeerImpl("R-Rudolph", "Rudolph", speed, true, true)
  private def unfit(name: String, speed: Double): Reindeer = ReindeerImpl(s"R-$name", name, speed, false, false)
  private def names(formation: Seq[Reindeer]): Seq[String] = formation.map(_.name)

  test("should assign Rudolph to position zero") {
    val formation = assigner.assignPositions(Seq(reindeer("Comet", 44.1), rudolph(30.0)))
    assertEquals(formation.head.name, "Rudolph")
  }

  test("should assign fastest reindeer first") {
    val formation = assigner.assignPositions(
      Seq(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5))
    )
    assertEquals(names(formation), Seq("Rudolph", "Comet", "Dasher", "Vixen"))
  }

  test("should filter out unfit reindeer") {
    val formation = assigner.assignPositions(Seq(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)))
    assertEquals(names(formation), Seq("Rudolph", "Dasher"))
  }

  test("should throw SleighCapacityException for team of one") {
    intercept[SleighCapacityException](assigner.assignPositions(Seq(rudolph(55.0))))
  }

  test("should throw SleighCapacityException for null list") {
    intercept[SleighCapacityException](assigner.assignPositions(null))
  }

  test("should throw SleighCapacityException when not enough fit reindeer") {
    intercept[SleighCapacityException](assigner.assignPositions(Seq(rudolph(55.0), unfit("Comet", 44.1))))
  }

  test("should return immutable formation") {
    val formation = assigner.assignPositions(Seq(rudolph(55.0), reindeer("Comet", 44.1)))
    val extended = formation :+ reindeer("Dasher", 42.5)
    assertEquals(formation.size, 2)
    assertEquals(extended.size, 3)
  }

  test("should use injected speed calculator") {
    val slowestFirst = DefaultSleighPositionAssigner(r => -r.speedRating)
    val formation = slowestFirst.assignPositions(Seq(rudolph(55.0), reindeer("Comet", 44.1), reindeer("Vixen", 39.8)))
    assertEquals(names(formation), Seq("Rudolph", "Vixen", "Comet"))
  }

  test("should reject null speed calculator") {
    intercept[IllegalArgumentException](DefaultSleighPositionAssigner(null))
  }
