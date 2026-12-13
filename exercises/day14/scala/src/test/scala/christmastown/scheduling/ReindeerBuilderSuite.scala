package christmastown.scheduling

class ReindeerBuilderSuite extends munit.FunSuite:

  test("should build reindeer with identifier") {
    val reindeer = ReindeerBuilder.aReindeer().withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
    assertEquals(reindeer.identifier, "R-001")
  }

  test("should build reindeer with name") {
    val reindeer = ReindeerBuilder.aReindeer().withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
    assertEquals(reindeer.name, "Dasher")
  }

  test("should build reindeer with speed rating") {
    val reindeer = ReindeerBuilder.aReindeer().withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
    assertEquals(reindeer.speedRating, 42.5)
  }

  test("should not be lead reindeer by default") {
    val reindeer = ReindeerBuilder.aReindeer().withIdentifier("R-001").withName("Dasher").withSpeedRating(42.5).build()
    assert(!reindeer.isLeadReindeer)
  }

  test("should mark as lead reindeer") {
    val reindeer = ReindeerBuilder
      .aReindeer()
      .withIdentifier("R-001")
      .withName("Rudolph")
      .withSpeedRating(55.0)
      .asLeadReindeer()
      .build()
    assert(reindeer.isLeadReindeer)
  }

  test("should mark as unfit for duty") {
    val reindeer = ReindeerBuilder
      .aReindeer()
      .withIdentifier("R-001")
      .withName("Dasher")
      .withSpeedRating(42.5)
      .unfitForDuty()
      .build()
    assert(!reindeer.isFitForDuty)
  }

  test("should return same builder for chaining") {
    val builder = ReindeerBuilder.aReindeer()
    assert(builder.withName("Dasher") eq builder)
  }

  test("should wrap validation error when name is missing") {
    val builder = ReindeerBuilder.aReindeer().withIdentifier("R-001").withSpeedRating(42.5)
    intercept[ReindeerSchedulingException](builder.build())
  }
