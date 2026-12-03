namespace WaterNetwork;

public sealed class FakeStationRepository : IStationRepository
{
    private readonly IReadOnlyList<Station> _stations;
    private readonly IReadOnlyDictionary<Guid, Measurement> _measurements;

    public FakeStationRepository(
        IReadOnlyList<Station> stations,
        IReadOnlyDictionary<Guid, Measurement> measurements)
    {
        _stations = stations;
        _measurements = measurements;
    }

    public TimeSpan ArtificialLatency { get; init; }
    public int GetAllCalls { get; private set; }
    public int GetLatestMeasurementCalls { get; private set; }
    public int GetLatestMeasurementsCalls { get; private set; }

    public IReadOnlyList<Station> GetAll()
    {
        GetAllCalls++;
        Pause();
        return _stations;
    }

    public Measurement? GetLatestMeasurement(Guid stationId)
    {
        GetLatestMeasurementCalls++;
        Pause();
        return _measurements.GetValueOrDefault(stationId);
    }

    public IReadOnlyDictionary<Guid, Measurement> GetLatestMeasurements(
        IReadOnlyCollection<Guid> stationIds)
    {
        GetLatestMeasurementsCalls++;
        Pause();

        return stationIds
            .Where(_measurements.ContainsKey)
            .ToDictionary(id => id, id => _measurements[id]);
    }

    public void ResetCounters()
    {
        GetAllCalls = 0;
        GetLatestMeasurementCalls = 0;
        GetLatestMeasurementsCalls = 0;
    }

    private void Pause()
    {
        if (ArtificialLatency > TimeSpan.Zero)
            Thread.Sleep(ArtificialLatency);
    }
}

