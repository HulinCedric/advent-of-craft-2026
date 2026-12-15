package christmastown.scheduling

class ReindeerSchedulerSuite extends munit.FunSuite:

  private def fit(name: String, speed: Double) = Reindeer(name, speed, true)
  private def unfit(name: String, speed: Double) = Reindeer(name, speed, false)
  private def names(team: Seq[Reindeer]) = ReindeerScheduler.formation(team).map(_.name)

  test("Rudolph leads even when he is not the fastest") {
    assertEquals(names(Seq(fit("Comet", 44.1), fit("Rudolph", 30.0))).head, "Rudolph")
  }

  test("the others fly fastest first") {
    assertEquals(
      names(Seq(fit("Vixen", 39.8), fit("Rudolph", 55.0), fit("Comet", 44.1), fit("Dasher", 42.5))),
      Seq("Rudolph", "Comet", "Dasher", "Vixen")
    )
  }

  test("unfit reindeer stay in the stable") {
    assertEquals(names(Seq(fit("Rudolph", 55.0), unfit("Comet", 44.1), fit("Dasher", 42.5))), Seq("Rudolph", "Dasher"))
  }

  test("a team of one is refused") {
    val refusal = intercept[IllegalArgumentException](ReindeerScheduler.formation(Seq(fit("Rudolph", 55.0))))
    assertEquals(refusal.getMessage, "requirement failed: Team size must be 2-9, got: 1")
  }

  test("a team of ten is refused") {
    val refusal = intercept[IllegalArgumentException](ReindeerScheduler.formation(ReindeerScheduler.StandardTeam :+ fit("Olive", 38.0)))
    assertEquals(refusal.getMessage, "requirement failed: Team size must be 2-9, got: 10")
  }

  test("a team needs two fit reindeer") {
    val refusal = intercept[IllegalArgumentException](ReindeerScheduler.formation(Seq(fit("Rudolph", 55.0), unfit("Comet", 44.1))))
    assertEquals(refusal.getMessage, "requirement failed: Not enough fit reindeer for duty, got: 1")
  }
