package christmastown.scheduling

import scala.collection.mutable.ListBuffer

class ReindeerSchedulerServiceSuite extends munit.FunSuite:

  private val events = ListBuffer.empty[SchedulingEvent]

  override def beforeEach(context: BeforeEach): Unit = events.clear()

  private def service(): ReindeerSchedulerService =
    val publisher = SchedulingEventPublisher()
    publisher.registerListener(event => events += event)
    ReindeerSchedulerService(DefaultSleighPositionAssigner(), publisher)

  private def reindeer(name: String, speed: Double): Reindeer =
    ReindeerBuilder.aReindeer().withIdentifier(s"R-$name").withName(name).withSpeedRating(speed).build()

  private def rudolph(speed: Double): Reindeer =
    ReindeerBuilder.aReindeer().withIdentifier("R-Rudolph").withName("Rudolph").withSpeedRating(speed).asLeadReindeer().build()

  private def unfit(name: String, speed: Double): Reindeer =
    ReindeerBuilder.aReindeer().withIdentifier(s"R-$name").withName(name).withSpeedRating(speed).unfitForDuty().build()

  private def names(result: SchedulingResult): Seq[String] = result.formation.map(_.name)

  test("should place Rudolph in lead even when he is not the fastest") {
    val result = service().scheduleTeam(Seq(reindeer("Comet", 44.1), rudolph(30.0)))
    assertEquals(names(result).head, "Rudolph")
  }

  test("should place the others fastest first") {
    val result = service().scheduleTeam(
      Seq(reindeer("Vixen", 39.8), rudolph(55.0), reindeer("Comet", 44.1), reindeer("Dasher", 42.5))
    )
    assertEquals(names(result), Seq("Rudolph", "Comet", "Dasher", "Vixen"))
  }

  test("should leave unfit reindeer out of the formation") {
    val result = service().scheduleTeam(Seq(rudolph(55.0), unfit("Comet", 44.1), reindeer("Dasher", 42.5)))
    assertEquals(names(result), Seq("Rudolph", "Dasher"))
  }

  test("should refuse a team of one") {
    assert(!service().scheduleTeam(Seq(rudolph(55.0))).isSuccess)
  }

  test("should refuse a team of ten") {
    val team = ReindeerFactory.createStandardTeam() :+ reindeer("Olive", 38.0)
    assert(!service().scheduleTeam(team).isSuccess)
  }

  test("should refuse a team with fewer than two fit reindeer") {
    assert(!service().scheduleTeam(Seq(rudolph(55.0), unfit("Comet", 44.1))).isSuccess)
  }

  test("should schedule standard team successfully") {
    assert(service().scheduleStandardTeam().isSuccess)
  }

  test("should schedule standard team of nine") {
    assertEquals(service().scheduleStandardTeam().formation.size, 9)
  }

  test("should return error message when team is too small") {
    val result = service().scheduleTeam(Seq(rudolph(55.0)))
    assertEquals(result.errorMessage, "Team size must be between 2 and 9, got: 1")
  }

  test("should publish success event when scheduling succeeds") {
    service().scheduleStandardTeam()
    assertEquals(events.head.eventType, EventType.Success)
  }

  test("should publish failed event when scheduling fails") {
    service().scheduleTeam(Seq(rudolph(55.0)))
    assertEquals(events.head.eventType, EventType.Failed)
  }

  test("should return failure for null team") {
    assert(!service().scheduleTeam(null).isSuccess)
  }

  test("should reject null position assigner") {
    intercept[IllegalArgumentException](ReindeerSchedulerService(null, SchedulingEventPublisher()))
  }
