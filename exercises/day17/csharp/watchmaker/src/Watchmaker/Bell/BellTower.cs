using Town.Desk;
using Town.History;
using Town.Registry;

namespace Town.Bell;

public sealed class BellTower(Roster roster, Escalation escalation, StationRegistry registry, Settings settings)
{
    public const string Callsign = "BELL";
    private readonly string _tower = settings.Text("bell.tower");
    private readonly int _rounds = settings.Number("bell.rounds");

    public bool Rings(Alarm alarm, DateTimeOffset at)
    {
        if (alarm.Level != Level.Red) return false;
        return roster.DeskEmpty || escalation.Due(alarm, at);
    }

    public Peal PealFor(Station station) => new(_tower, registry.Profile(station).Peal, _rounds);
}
