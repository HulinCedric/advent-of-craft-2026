// One test per rule of the missing-specs report, with its source.
class RationCalculatorTests extends munit.FunSuite:
  private val toyAssembly = Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000)
  private val forge = Workshop("Forge", WorkshopKind.FORGE, 5000)
  private val packingHall = Workshop("Packing Hall", WorkshopKind.PACKING, 1000)

  private def ration(role: Role, shift: Shift, stock: Int, workshop: Workshop = toyAssembly): Double =
    RationCalculator.dailyRationLitres(Elf("Any", workshop.name, role, shift), workshop, Tank(workshop.capacityLitres, stock))

  // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
  test("a craftsperson gets 3 litres per shift") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 1800), 3.0)
  }

  // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
  test("the night shift gets 50 percent more") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.NIGHT, 1800), 4.5)
  }

  // Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
  test("an apprentice gets 2 litres per shift") {
    assertEquals(ration(Role.APPRENTICE, Shift.DAY, 1800), 2.0)
    assertEquals(ration(Role.APPRENTICE, Shift.NIGHT, 1800), 3.0)
  }

  // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
  test("no reduction at 30 percent of capacity or above") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 600), 3.0)
  }

  // Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
  test("below 30 percent the ration is reduced proportionally") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 300), 1.5)
  }

  // Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
  test("the night bonus is reduced too") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.NIGHT, 300), 2.2)
  }

  // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
  test("never below the survival floor") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 60), 1.5)
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 0), 1.5)
  }

  // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
  test("the forge is exempt from the reduction") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 100, forge), 3.0)
    assertEquals(ration(Role.CRAFTSPERSON, Shift.NIGHT, 100, forge), 4.5)
  }

  // Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
  test("rounded down to one tenth of a litre") {
    assertEquals(ration(Role.CRAFTSPERSON, Shift.DAY, 299, packingHall), 2.9)
  }

  // Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
  test("a negative stock is refused") {
    intercept[IllegalArgumentException](ration(Role.CRAFTSPERSON, Shift.DAY, -5))
  }
