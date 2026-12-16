using Town.Registry;

namespace Town.Intake;

internal sealed class ContactLog(StationRegistry registry)
{
    private readonly Dictionary<Station, DateTimeOffset> _readings = new();

    internal bool Record(Signal signal)
    {
        var hadFirst = _readings.TryGetValue(signal.Station, out var first);
        _readings[signal.Station] = signal.At;
        var window = registry.Profile(signal.Station).Intake;
        if (!hadFirst || signal.At > first + window) return false;
        Reset(signal.Station);
        return true;
    }

    internal void Reset(Station station) => _readings.Remove(station);
}
