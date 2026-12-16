using System.Globalization;
using Town.Registry;

namespace Town.Rota;

public sealed class Rota
{
    private readonly IReadOnlyList<RotaLine> _lines;

    private Rota(IReadOnlyList<RotaLine> lines) => _lines = lines;

    public static Rota Load(string resource)
    {
        var text = Resources.Read(resource);
        if (text is null) return new Rota([]);
        var lines = Resources.Lines(text)
            .Where(line => !string.IsNullOrWhiteSpace(line) && !line.StartsWith('#'))
            .Select(line => line.Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries))
            .Select(cells => new RotaLine(Clock(cells[0]), Clock(cells[1]), cells[2]))
            .ToList();
        return new Rota(lines);
    }

    private static TimeOnly Clock(string value) =>
        TimeOnly.ParseExact(value, ["HH:mm", "HH:mm:ss"], CultureInfo.InvariantCulture);

    public string? PlannedAt(DateTimeOffset at)
    {
        var time = TimeOnly.FromTimeSpan(at.UtcDateTime.TimeOfDay);
        return _lines.FirstOrDefault(line => line.Covers(time))?.Clerk;
    }
}
