package christmastown.payroll

import java.time.LocalDate

class ContractSuite extends munit.FunSuite:

  private val AnyWeek = Week(LocalDate.of(2026, 12, 7))

  test("every run refuses an elf without a valid contract") {
    val noContract = Elf("e11", "Cocoa", 0, 38, 14, false, false)

    for payrun <- List(StandardPayrun(), NightShiftPayrun(), PeakSeasonPayrun(), OvertimePayrun()) do
      assertEquals(payrun.payoutFor(noContract, AnyWeek), Payout.Refused("No valid contract for e11"))
  }
