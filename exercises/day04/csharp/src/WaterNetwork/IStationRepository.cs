namespace WaterNetwork;

public interface IStationRepository
{
    IReadOnlyList<Station> GetAll();

    Measurement? GetLatestMeasurement(Guid stationId);

    IReadOnlyDictionary<Guid, Measurement> GetLatestMeasurements(
        IReadOnlyCollection<Guid> stationIds);
}

