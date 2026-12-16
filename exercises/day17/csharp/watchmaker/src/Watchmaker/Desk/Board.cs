using Town.Bell;
using Town.History;

namespace Town.Desk;

public sealed class Board(IncidentBook book, Roster roster, Suppression suppression, BellTower bell)
{
    internal IReadOnlyList<Tile> Paint(DateTimeOffset at) =>
        book.OpenAlarms()
            .Where(alarm => !alarm.IsSigned(at))
            .Where(alarm => !suppression.Hides(alarm, at))
            .OrderBy(alarm => alarm.OpenedAt)
            .Select(alarm => (alarm, name: Recipient(alarm, at)))
            .Where(pair => pair.name is not null)
            .Select(pair => new Tile(pair.alarm.Station, pair.alarm.Level, pair.name!))
            .ToList();

    private string? Recipient(Alarm alarm, DateTimeOffset at) =>
        bell.Rings(alarm, at) ? BellTower.Callsign : roster.Clerk;
}
