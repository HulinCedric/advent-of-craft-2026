package town.xmas.water;

import java.util.ArrayList;
import java.util.List;

public final class StationHealthService {
    private final IStationRepository repository;

    public StationHealthService(IStationRepository repository) {
        this.repository = repository;
    }

    public List<StationHealth> getHealthReport() {
        var stations = repository.getAll();
        var result = new ArrayList<StationHealth>();

        for (var station : stations) {
            var latest = repository.getLatestMeasurement(station.id());
            result.add(new StationHealth(
                station.name(),
                latest != null ? latest.pressure() : 0,
                latest != null ? latest.recordedAt() : null));
        }

        return List.copyOf(result);
    }
}
