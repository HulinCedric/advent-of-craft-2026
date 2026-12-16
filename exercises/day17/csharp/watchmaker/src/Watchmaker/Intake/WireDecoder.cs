using Town.Registry;

namespace Town.Intake;

public sealed class WireDecoder(StationRegistry registry)
{
    public Signal? Decode(DateTimeOffset at, string wire)
    {
        var parts = wire.Trim().Split('-', '/', ' ');
        if (parts.Length != 2) return null;
        Kind? kind = parts[1] switch
        {
            "W" => Kind.Watch,
            "T" => Kind.Trip,
            "C" => Kind.Clear,
            _ => null,
        };
        if (kind is null) return null;
        return registry.ByCode(parts[0]) is { } station ? new Signal(at, station, kind.Value) : null;
    }
}
