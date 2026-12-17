package christmastown.payroll

import java.time.LocalDate

class PaySuite extends munit.FunSuite:

  private val AnyWeek = Week(LocalDate.of(2026, 12, 7))

  test("a pay is rounded half up to the cent") {
    assertEquals(Pay("e11", AnyWeek, 0.125, "REG").amount, 0.13)
    assertEquals(Pay("e11", AnyWeek, 0.124, "REG").amount, 0.12)
    assertEquals(Pay("e11", AnyWeek, 456.0, "REG").amount, 456.0)
  }
