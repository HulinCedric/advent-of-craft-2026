namespace WaterNetwork;

public sealed class StationHealthService(IStationRepository repository)
{
    public IReadOnlyList<StationHealth> GetHealthReport()
    {
        var stations = repository.GetAll();
        var result = new List<StationHealth>();

        foreach (var station in stations)
        {
            var latest = repository.GetLatestMeasurement(station.Id);

            result.Add(new StationHealth(
                station.Name,
                latest?.Pressure ?? 0,
                latest?.RecordedAt));
        }

        return result;
    }
}

