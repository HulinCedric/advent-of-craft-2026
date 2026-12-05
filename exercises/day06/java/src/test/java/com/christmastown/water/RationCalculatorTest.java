package com.christmastown.water;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RationCalculatorTest {
    private static final Workshop TOY_ASSEMBLY = new Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000);

    @Test
    void a_day_shift_elf_gets_3_litres() {
        var pip = new Elf("Pip", "Toy Assembly", Role.CRAFTSPERSON, Shift.DAY);

        assertEquals(3.0, new RationCalculator().dailyRationLitres(pip, TOY_ASSEMBLY, 1800));
    }
}
