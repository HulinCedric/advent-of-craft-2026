package town.xmas.water;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface IStationRepository {
    List<Station> getAll();

    Measurement getLatestMeasurement(UUID stationId);

    Map<UUID, Measurement> getLatestMeasurements(Collection<UUID> stationIds);
}
