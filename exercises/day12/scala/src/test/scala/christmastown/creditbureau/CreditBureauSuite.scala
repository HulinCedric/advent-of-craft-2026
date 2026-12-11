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
