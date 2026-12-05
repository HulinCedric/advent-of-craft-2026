namespace WaterNetwork;

public sealed class FakeStationRepository(
    IReadOnlyList<Station> stations,
    IReadOnlyDictionary<Guid, Measurement> measurements) : IStationRepository
{
    public IReadOnlyList<Station> GetAll() => stations;

    public Measurement? GetLatestMeasurement(Guid stationId)
        => measurements.GetValueOrDefault(stationId);

    public IReadOnlyDictionary<Guid, Measurement> GetLatestMeasurements(
        IReadOnlyCollection<Guid> stationIds)
        => stationIds
            .Where(measurements.ContainsKey)
            .ToDictionary(id => id, id => measurements[id]);
}

