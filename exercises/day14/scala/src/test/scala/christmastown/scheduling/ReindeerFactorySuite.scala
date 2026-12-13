package christmastown.scheduling

class ReindeerFactorySuite extends munit.FunSuite:

  test("should create standard team of nine") {
    assertEquals(ReindeerFactory.createStandardTeam().size, 9)
  }

  test("should create standard team with Rudolph") {
    assert(ReindeerFactory.createStandardTeam().exists(_.name == "Rudolph"))
  }

  test("should create immutable standard team") {
    val team = ReindeerFactory.createStandardTeam()
    val extended = team :+ team.head
    assertEquals(team.size, 9)
    assertEquals(extended.size, 10)
  }
