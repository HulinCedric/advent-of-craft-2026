package com.christmastown.payroll;

import static com.christmastown.payroll.Roster.PEAK_WEEK;
import static com.christmastown.payroll.Roster.DAY_ELVES;
import static com.christmastown.payroll.Roster.HEAVY_TIMESHEETS;
import static com.christmastown.payroll.Roster.NIGHT_ELVES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

class PayrollGoldenMasterTest {

    private static final Path APPROVED = Path.of("src/test/resources/payroll.approved.txt");
    private static final Path RECEIVED = Path.of("src/test/resources/payroll.received.txt");

    @Test
    void payrunsKeepPayingTheSameWay() throws IOException {
        StringBuilder out = new StringBuilder();
        section(out, "standard", new StandardPayrun(), DAY_ELVES);
        section(out, "night shift", new NightShiftPayrun(), NIGHT_ELVES);
        section(out, "peak season", new PeakSeasonPayrun(), DAY_ELVES);
        section(out, "overtime", new OvertimePayrun(), HEAVY_TIMESHEETS);
        verify(out.toString());
    }

    private static void section(StringBuilder out, String title, Payrun payrun, List<Elf> elves) {
        out.append("# ").append(title).append('\n');
        for (Elf elf : elves) {
            out.append(elf.id()).append(' ').append(render(payrun, elf)).append('\n');
        }
    }

    private static String render(Payrun payrun, Elf elf) {
        try {
            Pay pay = payrun.pay(elf, PEAK_WEEK);
            return String.format(Locale.ROOT, "%s %.2f", pay.kind(), pay.amount());
        } catch (RuntimeException refused) {
            return "REFUSED " + refused.getMessage();
        }
    }

    private static void verify(String actual) throws IOException {
        if (!Files.exists(APPROVED)) {
            Files.writeString(RECEIVED, actual, StandardCharsets.UTF_8);
            fail("No approved file yet. Review " + RECEIVED + " and rename it to " + APPROVED);
        }
        String approved = Files.readString(APPROVED, StandardCharsets.UTF_8).replace("\r\n", "\n");
        if (!approved.equals(actual)) {
            Files.writeString(RECEIVED, actual, StandardCharsets.UTF_8);
        } else {
            Files.deleteIfExists(RECEIVED);
        }
        assertEquals(approved, actual);
    }
}
