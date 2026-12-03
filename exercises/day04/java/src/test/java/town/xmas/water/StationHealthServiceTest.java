package town.xmas.water;

import java.util.LinkedHashMap;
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
