package town.xmas.water;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class FakeStationRepository implements IStationRepository {
    private final List<Station> stations;
    private final Map<UUID, Measurement> measurements;
    private long artificialLatencyMillis;
    private int getAllCalls;
    private int getLatestMeasurementCalls;
    private int getLatestMeasurementsCalls;

    public FakeStationRepository(List<Station> stations, Map<UUID, Measurement> measurements) {
        this.stations = List.copyOf(stations);
        this.measurements = Map.copyOf(measurements);
    }

    public void setArtificialLatencyMillis(long artificialLatencyMillis) {
        this.artificialLatencyMillis = artificialLatencyMillis;
    }

    public int getGetAllCalls() {
        return getAllCalls;
    }

    public int getGetLatestMeasurementCalls() {
        return getLatestMeasurementCalls;
    }

    public int getGetLatestMeasurementsCalls() {
        return getLatestMeasurementsCalls;
    }

    public void resetCounters() {
        getAllCalls = 0;
        getLatestMeasurementCalls = 0;
        getLatestMeasurementsCalls = 0;
    }

    @Override
    public List<Station> getAll() {
        getAllCalls++;
        pause();
        return stations;
    }

    @Override
    public Measurement getLatestMeasurement(UUID stationId) {
        getLatestMeasurementCalls++;
        pause();
        return measurements.get(stationId);
    }

    @Override
    public Map<UUID, Measurement> getLatestMeasurements(Collection<UUID> stationIds) {
        getLatestMeasurementsCalls++;
        pause();

        var result = new LinkedHashMap<UUID, Measurement>();
        for (var stationId : stationIds) {
            var measurement = measurements.get(stationId);
            if (measurement != null) {
                result.put(stationId, measurement);
            }
        }
        return Map.copyOf(result);
    }

    private void pause() {
        if (artificialLatencyMillis <= 0) {
            return;
        }
        try {
            Thread.sleep(artificialLatencyMillis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
