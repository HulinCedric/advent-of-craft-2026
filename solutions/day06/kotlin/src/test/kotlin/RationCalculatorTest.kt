import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

// One test per rule of the missing-specs report, with its source.
class RationCalculatorTest {
    private val toyAssembly = Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000)
    private val forge = Workshop("Forge", WorkshopKind.FORGE, 5000)
    private val packingHall = Workshop("Packing Hall", WorkshopKind.PACKING, 1000)

    private fun ration(role: Role, shift: Shift, stock: Int, workshop: Workshop = toyAssembly) =
        dailyRationLitres(Elf("Any", workshop.name, role, shift), workshop, Tank(workshop.capacityLitres, stock))

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    @Test
    fun `a craftsperson gets 3 litres per shift`() =
        assertEquals(3.0, ration(Role.CRAFTSPERSON, Shift.DAY, 1800))

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    @Test
    fun `the night shift gets 50 percent more`() =
        assertEquals(4.5, ration(Role.CRAFTSPERSON, Shift.NIGHT, 1800))

    // Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
    @ParameterizedTest
    @CsvSource("DAY, 2.0", "NIGHT, 3.0")
    fun `an apprentice gets 2 litres per shift`(shift: Shift, expected: Double) =
        assertEquals(expected, ration(Role.APPRENTICE, shift, 1800))

    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    @Test
    fun `no reduction at 30 percent of capacity or above`() =
        assertEquals(3.0, ration(Role.CRAFTSPERSON, Shift.DAY, 600))

    // Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
    @Test
    fun `below 30 percent the ration is reduced proportionally`() =
        assertEquals(1.5, ration(Role.CRAFTSPERSON, Shift.DAY, 300))

    // Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
    @Test
    fun `the night bonus is reduced too`() =
        assertEquals(2.2, ration(Role.CRAFTSPERSON, Shift.NIGHT, 300))

    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    @ParameterizedTest
    @ValueSource(ints = [60, 0])
    fun `never below the survival floor`(stock: Int) =
        assertEquals(1.5, ration(Role.CRAFTSPERSON, Shift.DAY, stock))

    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    @ParameterizedTest
    @CsvSource("DAY, 3.0", "NIGHT, 4.5")
    fun `the forge is exempt from the reduction`(shift: Shift, expected: Double) =
        assertEquals(expected, ration(Role.CRAFTSPERSON, shift, 100, forge))

    // Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
    @Test
    fun `rounded down to one tenth of a litre`() =
        assertEquals(2.9, ration(Role.CRAFTSPERSON, Shift.DAY, 299, packingHall))

    // Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
    @Test
    fun `a negative stock is refused`() {
        assertThrows<IllegalArgumentException> { ration(Role.CRAFTSPERSON, Shift.DAY, -5) }
    }
}
