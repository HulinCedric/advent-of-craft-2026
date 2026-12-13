package christmastown.scheduling

class ReindeerImplSuite extends munit.FunSuite:

  test("should return identifier") {
    assertEquals(ReindeerImpl("R-001", "Dasher", 42.5, false, true).identifier, "R-001")
  }

  test("should return name") {
    assertEquals(ReindeerImpl("R-001", "Dasher", 42.5, false, true).name, "Dasher")
  }

  test("should return speed rating") {
    assertEquals(ReindeerImpl("R-001", "Dasher", 42.5, false, true).speedRating, 42.5)
  }

  test("should return lead reindeer flag") {
    assert(ReindeerImpl("R-001", "Rudolph", 55.0, true, true).isLeadReindeer)
  }

  test("should reject blank name") {
    intercept[IllegalArgumentException](ReindeerImpl("R-001", "  ", 42.5, false, true))
  }

  test("should reject zero speed") {
    intercept[IllegalArgumentException](ReindeerImpl("R-001", "Dasher", 0, false, true))
  }

  test("should be equal when identifiers are equal") {
    assertEquals(ReindeerImpl("R-001", "Dasher", 42.5, false, true), ReindeerImpl("R-001", "Dancer", 41.0, false, true))
  }

  test("should not be equal when identifiers differ") {
    assertNotEquals(ReindeerImpl("R-001", "Dasher", 42.5, false, true), ReindeerImpl("R-002", "Dasher", 42.5, false, true))
  }

  test("should format toString") {
    assert(ReindeerImpl("R-001", "Dasher", 42.5, false, true).toString.startsWith("Reindeer[id=R-001, name=Dasher"))
  }
