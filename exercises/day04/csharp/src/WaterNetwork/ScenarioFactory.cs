namespace WaterNetwork;

public static class ScenarioFactory
{
    public static (IReadOnlyList<Station> Stations,
        IReadOnlyDictionary<Guid, Measurement> Measurements) Create(
        int stationCount)
    {
        var recordedAt = new DateTimeOffset(2026, 12, 24, 8, 0, 0, TimeSpan.Zero);
        var stations = Enumerable.Range(1, stationCount)
            .Select(number => new Station(
                Guid.Parse($"00000000-0000-0000-0000-{number:000000000000}"),
                $"Station {number}"))
            .ToArray();

        var measurements = stations.ToDictionary(
            station => station.Id,
            station => new Measurement(
                station.Id,
                Pressure: 4.2,
                recordedAt));

        return (stations, measurements);
    }
}

