package christmastown.creditbureau

class CreditBureauSuite extends munit.FunSuite:
  private val bureau = new CreditBureau
  private val goodRecord = CraftAllocationRequest("Jingle", "Deluxe Train Set", BigDecimal(400), 12, 8, 1)

  test("should approve when elf has good record") {
    val decision = bureau.evaluate(goodRecord)

    assertEquals(decision.result, AllocationResult.Approved)
  }

  test("should return full budget when approved") {
    val decision = bureau.evaluate(goodRecord)

    assertEquals(decision.approvedBudget, BigDecimal(400))
  }

  test("should partially approve when medium risk and budget too high") {
    val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal(350), 3, 6, 2)

    val decision = bureau.evaluate(request)

    assertEquals(decision.result, AllocationResult.Partial)
    assertEquals(decision.approvedBudget, BigDecimal(200))
  }

  test("should reject when elf has poor record") {
    val request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", BigDecimal(300), 1, 2, 2)

    val decision = bureau.evaluate(request)

    assertEquals(decision.result, AllocationResult.Rejected)
    assertEquals(decision.approvedBudget, BigDecimal(0))
  }

  test("should reject when elf delivered nothing") {
    val request = CraftAllocationRequest("Grumble", "Experimental Snow Globe", BigDecimal(100), 2, 0, 0)

    val decision = bureau.evaluate(request)

    assertEquals(decision.result, AllocationResult.Rejected)
  }

  test("should reject rehired elf on probation whatever their old record") {
    val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal(400), 0, 8, 1)

    val decision = bureau.evaluate(request)

    assertEquals(decision.result, AllocationResult.Rejected)
    assertEquals(decision.approvedBudget, BigDecimal(0))
  }

  test("should tell rehired elf they are on probation") {
    val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal(400), 0, 8, 1)

    val decision = bureau.evaluate(request)

    assertEquals(
      decision,
      AllocationDecision(AllocationResult.Rejected, BigDecimal(0), "On probation: less than one year of service")
    )
  }

  test("should tell medium risk elf their budget was capped") {
    val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal(350), 3, 6, 2)

    val decision = bureau.evaluate(request)

    assertEquals(
      decision,
      AllocationDecision(AllocationResult.Partial, BigDecimal(200), "Accepted but at medium risk, budget capped at 200")
    )
  }

  test("should tell medium risk elf their cap even when request fits under it") {
    val request = CraftAllocationRequest("Tinker", "Robotic Reindeer", BigDecimal(150), 3, 6, 2)

    val decision = bureau.evaluate(request)

    assertEquals(
      decision,
      AllocationDecision(AllocationResult.Approved, BigDecimal(150), "Accepted but at medium risk, budget capped at 200")
    )
  }

  test("should not put elf on probation after one year of service") {
    val request = CraftAllocationRequest("Sprocket", "Clockwork Nutcracker", BigDecimal(400), 1, 8, 1)

    val decision = bureau.evaluate(request)

    assertEquals(decision, AllocationDecision(AllocationResult.Approved, BigDecimal(400)))
  }
