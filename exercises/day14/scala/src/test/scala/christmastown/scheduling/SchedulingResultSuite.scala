package christmastown.scheduling

class SchedulingResultSuite extends munit.FunSuite:

  private val dasher: Reindeer = ReindeerImpl("R-001", "Dasher", 42.5, false, true)

  test("should be successful when created with success") {
    assert(SchedulingResult.success(Seq(dasher)).isSuccess)
  }

  test("should not be successful when created with failure") {
    assert(!SchedulingResult.failure("boom").isSuccess)
  }

  test("should return error message when failed") {
    assertEquals(SchedulingResult.failure("boom").errorMessage, "boom")
  }

  test("should return formation or throw when successful") {
    assertEquals(SchedulingResult.success(Seq(dasher)).getFormationOrThrow, Seq(dasher))
  }

  test("should throw from getFormationOrThrow when failed") {
    intercept[ReindeerSchedulingException](SchedulingResult.failure("boom").getFormationOrThrow)
  }

  test("should format success toString") {
    assertEquals(SchedulingResult.success(Seq(dasher)).toString, "SchedulingResult[SUCCESS, formation=1 reindeer]")
  }
