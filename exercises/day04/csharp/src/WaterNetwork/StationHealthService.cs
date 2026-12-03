namespace WaterNetwork;

public sealed class StationHealthService(IStationRepository repository)
{
    public IReadOnlyList<StationHealth> GetHealthReport()
    {
        var stations = repository.GetAll();
        var result = new List<StationHealth>();

        var measurements = repository.GetLatestMeasurements(stations.Select(s => s.Id).ToList());

        result.AddRange(
            from station in stations
            join measurement in measurements on station.Id equals measurement.Key into stationMeasurements
            from measurement in stationMeasurements.DefaultIfEmpty()
            let latest = measurement.Value
            select new StationHealth(
                station.Name,
                latest?.Pressure ?? 0,
                latest?.RecordedAt));

        return result;
    }
}
