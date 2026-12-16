package town;

import java.util.List;
import org.junit.jupiter.api.Test;
import town.archive.LegacyLogFormat;
import town.archive.Report;
import town.registry.StationRegistry;
import static org.junit.jupiter.api.Assertions.*;

class LegacyLogFormatTest {
    private final LegacyLogFormat format = new LegacyLogFormat(StationRegistry.load(), 19);

    @Test void a_notebook_page_becomes_a_report() {
        var page = List.of("13/12/98 03:06:33 IN Fig", "13/12/98 03:06:38 RE-T", "13/12/98 03:07:13 SIG RE");
        assertEquals("1998-12-13 | RESERVOIR | 03:06:33 SHIFT Fig, 03:06:38 TRIP RESERVOIR, 03:07:13 ACK RESERVOIR | 03:08:00",
                format.convert(page, "RESERVOIR", "03:08:00"));
    }

    @Test void a_converted_page_can_be_replayed() {
        var page = List.of("04/12/99 00:10:31 IN Plum", "04/12/99 00:10:41 SL-T");
        assertEquals("RED@Plum", Report.parse(format.convert(page, "SLEIGH", "00:11:00")).replay());
    }

    @Test void unknown_codes_are_refused() {
        assertThrows(IllegalArgumentException.class,
                () -> format.convert(List.of("04/12/99 00:10:41 XX-T"), "SLEIGH", "00:11:00"));
    }
}
