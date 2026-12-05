package town.xmas.water;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StationHealthServiceTest {
    @Test
    void buildsAHealthReportForEveryStation() {
        var scenario = ScenarioFactory.create(3);
        var repository = new FakeStationRepository(
            scenario.stations(),
            scenario.measurements());

        var report = new StationHealthService(repository).getHealthReport();

        assertEquals(3, report.size());
        assertTrue(report.stream().allMatch(health -> health.pressure() == 4.2));
    }

    @Test
    void keepsStationNamesAndOrderWhenOnlySomeHaveMeasurements() {
        var dry = new Station(UUID.randomUUID(), "Dry station");
        var pumping = new Station(UUID.randomUUID(), "Pumping station");
        var recordedAt = OffsetDateTime.of(2026, 12, 24, 8, 0, 0, 0, ZoneOffset.UTC);
        var repository = new FakeStationRepository(
            List.of(dry, pumping),
            Map.of(pumping.id(), new Measurement(pumping.id(), 4.2, recordedAt)));

        var report = new StationHealthService(repository).getHealthReport();

        assertEquals(
            List.of(new StationHealth(dry.name(), 0, null), new StationHealth(pumping.name(), 4.2, recordedAt)),
            report);
    }

    @Test
    void keepsZeroPressureWhenAMeasurementIsMissing() {
        var station = new Station(UUID.randomUUID(), "Dry station");
        var repository = new FakeStationRepository(
            java.util.List.of(station),
            new LinkedHashMap<>());

        var report = new StationHealthService(repository).getHealthReport();

        assertEquals(1, report.size());
        assertEquals(0, report.getFirst().pressure());
        assertNull(report.getFirst().recordedAt());
    }
}
