class RationCalculatorTests extends munit.FunSuite:
  private val toyAssembly = Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000)

  test("a day shift elf gets 3 litres") {
    val pip = Elf("Pip", "Toy Assembly", Role.CRAFTSPERSON, Shift.DAY)

    assertEquals(RationCalculator.dailyRationLitres(pip, toyAssembly, 1800), 3.0)
  }
