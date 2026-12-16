package town;

import org.junit.jupiter.api.Test;
import town.archive.Report;
import static org.junit.jupiter.api.Assertions.*;

class ReplayTest {
    private static String pumps(String events, String time) {
        return Report.parse("2026-12-01 | PUMPS | 03:00:00 SHIFT Ivy, " + events + " | " + time).replay();
    }

    @Test void operator_sees_the_station_on_the_board() {
        assertEquals("RED@Ivy", pumps("03:04:00 TRIP PUMPS", "03:05:00"));
    }

    @Test void morning_log_at_the_pump_house() {
        assertEquals("YELLOW@Ivy", pumps("03:01:00 WATCH PUMPS, 03:01:12 WATCH PUMPS", "03:02:00"));
    }

    @Test void report_is_repeatable() {
        var entry = Report.parse("2003-11-18 | MILL | 03:01:11 SHIFT Kit, 03:04:00 TRIP MILL | 03:10:00");
        assertEquals("RED@Kit", entry.replay());
        assertEquals("RED@Kit", entry.replay());
    }

    @Test void can_look_at_a_single_station() {
        assertEquals("DARK", pumps("03:04:00 TRIP MILL", "03:05:00"));
    }

    @Test void events_after_the_snapshot_are_rejected() {
        assertThrows(IllegalArgumentException.class, () -> pumps("03:04:00 TRIP MILL", "03:03:59"));
    }

    @Test void events_cannot_go_backwards() {
        assertThrows(IllegalArgumentException.class,
                () -> pumps("03:04:00 TRIP MILL, 03:01:00 ACK MILL", "03:05:00"));
    }
}
