package christmastown.scheduling

class AbsoluteSpeedCalculatorSuite extends munit.FunSuite:

  test("should return same instance every time") {
    assert(AbsoluteSpeedCalculator.getInstance eq AbsoluteSpeedCalculator.getInstance)
  }

  test("should return speed rating as effective speed") {
    val dasher = ReindeerImpl("R-001", "Dasher", 42.5, false, true)
    assertEquals(AbsoluteSpeedCalculator.getInstance.calculateEffectiveSpeed(dasher), 42.5)
  }

  test("should sort fastest first with ordering") {
    val vixen = ReindeerImpl("R-001", "Vixen", 39.8, false, true)
    val comet = ReindeerImpl("R-002", "Comet", 44.1, false, true)
    val sorted = Seq[Reindeer](vixen, comet).sorted(using AbsoluteSpeedCalculator.getInstance.toOrdering)
    assertEquals(sorted, Seq[Reindeer](comet, vixen))
  }
