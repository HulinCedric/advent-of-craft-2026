using Town.Registry;

namespace Town.History;

public sealed class IncidentBook(StationRegistry registry)
{
    private readonly Dictionary<Station, Alarm> _current = new();
    private readonly List<Alarm> _ledger = [];
    private readonly List<Action<Alarm>> _openings = [];

    public void OnOpening(Action<Alarm> listener) => _openings.Add(listener);

    public void Report(Station station, Level level, DateTimeOffset at)
    {
        if (_current.TryGetValue(station, out var alarm))
        {
            alarm.Raise(level, at);
            return;
        }
        alarm = new Alarm(station, level, at);
        _ledger.Add(alarm);
        _current[station] = alarm;
        foreach (var listener in _openings) listener(alarm);
    }

    public void Sign(Station station, DateTimeOffset at)
    {
        var hold = registry.Profile(station).Hold ?? Signature.StandardHold;
        Open(station)?.Sign(new Signature(at, hold));
    }

    public void Close(Station station, DateTimeOffset at)
    {
        if (_current.Remove(station, out var alarm)) alarm.Close(at);
    }

    public Alarm? Open(Station station) => _current.GetValueOrDefault(station);

    public IReadOnlyList<Alarm> OpenAlarms() =>
        Enum.GetValues<Station>().Where(_current.ContainsKey).Select(station => _current[station]).ToList();

    public IReadOnlyList<Alarm> Ledger() => _ledger.ToList();
}
