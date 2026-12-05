import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RationCalculatorTest {
    private val toyAssembly = Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000)

    @Test
    fun `a day shift elf gets 3 litres`() {
        val pip = Elf("Pip", "Toy Assembly", Role.CRAFTSPERSON, Shift.DAY)

        assertEquals(3.0, dailyRationLitres(pip, toyAssembly, 1800))
    }
}
