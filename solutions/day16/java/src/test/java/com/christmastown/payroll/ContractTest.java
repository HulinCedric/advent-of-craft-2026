package com.christmastown.payroll;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class ContractTest {

    private static final Week ANY_WEEK = new Week(LocalDate.of(2026, 12, 7));

    static Stream<Payrun> everyRun() {
        return Stream.of(new StandardPayrun(), new NightShiftPayrun(), new PeakSeasonPayrun(), new OvertimePayrun());
    }

    @ParameterizedTest
    @MethodSource("everyRun")
    void everyRunRefusesAnElfWithoutAValidContract(Payrun payrun) {
        Elf noContract = new Elf("e11", "Cocoa", 0, 38, 14, false, false);

        Payout payout = payrun.payoutFor(noContract, ANY_WEEK);

        assertEquals(new Payout.Refused("No valid contract for e11"), payout);
    }
}
