package com.christmastown.water;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** One test per rule of the missing-specs report, with its source. */
class RationCalculatorTest {
    private static final Workshop TOY_ASSEMBLY = new Workshop("Toy Assembly", WorkshopKind.ASSEMBLY, 2000);
    private static final Workshop FORGE = new Workshop("Forge", WorkshopKind.FORGE, 5000);
    private static final Workshop PACKING_HALL = new Workshop("Packing Hall", WorkshopKind.PACKING, 1000);

    private static double ration(Role role, Shift shift, int stock) {
        return ration(role, shift, stock, TOY_ASSEMBLY);
    }

    private static double ration(Role role, Shift shift, int stock, Workshop workshop) {
        var elf = new Elf("Any", workshop.name(), role, shift);
        var tank = new Tank(workshop.capacityLitres(), stock);
        return new RationCalculator().dailyRationLitres(elf, workshop, tank);
    }

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    @Test
    void a_craftsperson_gets_3_litres_per_shift() {
        assertEquals(3.0, ration(Role.CRAFTSPERSON, Shift.DAY, 1800));
    }

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    @Test
    void the_night_shift_gets_50_percent_more() {
        assertEquals(4.5, ration(Role.CRAFTSPERSON, Shift.NIGHT, 1800));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
    @ParameterizedTest
    @CsvSource({"DAY, 2.0", "NIGHT, 3.0"})
    void an_apprentice_gets_2_litres_per_shift(Shift shift, double expected) {
        assertEquals(expected, ration(Role.APPRENTICE, shift, 1800));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    @Test
    void no_reduction_at_30_percent_of_capacity_or_above() {
        assertEquals(3.0, ration(Role.CRAFTSPERSON, Shift.DAY, 600));
    }

    // Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
    @Test
    void below_30_percent_the_ration_is_reduced_proportionally() {
        assertEquals(1.5, ration(Role.CRAFTSPERSON, Shift.DAY, 300));
    }

    // Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
    @Test
    void the_night_bonus_is_reduced_too() {
        assertEquals(2.2, ration(Role.CRAFTSPERSON, Shift.NIGHT, 300));
    }

    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    @ParameterizedTest
    @ValueSource(ints = {60, 0})
    void never_below_the_survival_floor(int stock) {
        assertEquals(1.5, ration(Role.CRAFTSPERSON, Shift.DAY, stock));
    }

    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    @ParameterizedTest
    @CsvSource({"DAY, 3.0", "NIGHT, 4.5"})
    void the_forge_is_exempt_from_the_reduction(Shift shift, double expected) {
        assertEquals(expected, ration(Role.CRAFTSPERSON, shift, 100, FORGE));
    }

    // Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
    @Test
    void rounded_down_to_one_tenth_of_a_litre() {
        assertEquals(2.9, ration(Role.CRAFTSPERSON, Shift.DAY, 299, PACKING_HALL));
    }

    // Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
    @Test
    void a_negative_stock_is_refused() {
        assertThrows(IllegalArgumentException.class, () -> ration(Role.CRAFTSPERSON, Shift.DAY, -5));
    }
}
