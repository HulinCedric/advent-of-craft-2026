namespace WaterNetwork;

public sealed record Station(Guid Id, string Name);

public sealed record Measurement(
    Guid StationId,
    double Pressure,
    DateTimeOffset RecordedAt);

public sealed record StationHealth(
    string StationName,
    double Pressure,
    DateTimeOffset? RecordedAt)
{
    public static StationHealth From(Station station, Measurement? measurement)
        => new(
            station.Name,
            measurement?.Pressure ?? 0,
            measurement?.RecordedAt);
}