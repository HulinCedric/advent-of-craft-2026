package com.christmastown.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PayTest {

    private static final Week ANY_WEEK = new Week(LocalDate.of(2026, 12, 7));

    @ParameterizedTest
    @CsvSource({"0.125, 0.13", "0.124, 0.12", "456.0, 456.0"})
    void aPayIsRoundedHalfUpToTheCent(double amount, double rounded) {
        Pay pay = new Pay("e11", ANY_WEEK, amount, "REG");

        assertEquals(rounded, pay.amount());
    }
}
