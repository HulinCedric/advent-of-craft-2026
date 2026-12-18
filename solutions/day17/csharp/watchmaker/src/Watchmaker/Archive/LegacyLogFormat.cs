using System.Globalization;
using Town.Registry;

namespace Town.Archive;

public sealed class LegacyLogFormat(StationRegistry registry, int century)
{
    public string Convert(IEnumerable<string> notebook, string station, string observation)
    {
        DateOnly? day = null;
        var events = new List<string>();
        foreach (var line in notebook)
        {
            var cells = line.Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries);
            if (cells.Length < 3) throw new ArgumentException($"Unreadable notebook line: {line}");
            day = Date(cells[0]);
            events.Add($"{cells[1]} {Command(cells[2], cells.Length > 3 ? cells[3] : "")}");
        }
        if (day is null) throw new ArgumentException("Empty notebook page");
        return $"{day.Value:yyyy-MM-dd} | {station} | {string.Join(", ", events)} | {observation}";
    }

    private DateOnly Date(string cell)
    {
        var parsed = DateOnly.ParseExact(cell, "dd/MM/yy", CultureInfo.InvariantCulture);
        var year = century * 100 + parsed.Year % 100;
        return new DateOnly(year, parsed.Month, Math.Min(parsed.Day, DateTime.DaysInMonth(year, parsed.Month)));
    }

    private string Command(string code, string operand) => code switch
    {
        "IN" => $"SHIFT {operand}",
        "OUT" => "OFF",
        "SIG" => $"ACK {Station(operand)}",
        "PERMIT" => $"WORK {Station(operand)}",
        "DONE" => $"END {Station(operand)}",
        _ => Wire(code),
    };

    private string Wire(string code)
    {
        var parts = code.Split('-');
        if (parts.Length != 2) throw new ArgumentException($"Unknown notebook code {code}");
        var kind = parts[1] switch
        {
            "W" => "WATCH",
            "T" => "TRIP",
            "C" => "CLEAR",
            _ => throw new ArgumentException($"Unknown signal {parts[1]}"),
        };
        return $"{kind} {Station(parts[0])}";
    }

    private string Station(string code) =>
        registry.ByCode(code)?.Label() ?? throw new ArgumentException($"Unknown station code {code}");
}
