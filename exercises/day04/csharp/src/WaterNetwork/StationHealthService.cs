namespace WaterNetwork;

public sealed class StationHealthService(IStationRepository repository)
{
    public IReadOnlyList<StationHealth> GetHealthReport()
    {
        var stations = repository.GetAll();
        var measurements = repository.GetLatestMeasurements(stations.Select(s => s.Id).ToList());

        return stations
            .Select(station => StationHealth.From(station, measurements.GetValueOrDefault(station.Id)))
            .ToList();
    }
}