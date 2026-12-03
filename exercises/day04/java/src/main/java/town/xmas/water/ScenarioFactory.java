package town.xmas.water;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ScenarioFactory {
    private ScenarioFactory() {}

    public static Scenario create(int stationCount) {
        var recordedAt = OffsetDateTime.of(2026, 12, 24, 8, 0, 0, 0, ZoneOffset.UTC);
        var stations = new ArrayList<Station>();
        var measurements = new LinkedHashMap<UUID, Measurement>();

        for (int number = 1; number <= stationCount; number++) {
            var id = UUID.fromString(String.format("00000000-0000-0000-0000-%012d", number));
            stations.add(new Station(id, "Station " + number));
            measurements.put(id, new Measurement(id, 4.2, recordedAt));
        }

        return new Scenario(List.copyOf(stations), Map.copyOf(measurements));
    }

    public record Scenario(List<Station> stations, Map<UUID, Measurement> measurements) {}
}
