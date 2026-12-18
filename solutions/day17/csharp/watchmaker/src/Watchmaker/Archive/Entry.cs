using System.Globalization;
using System.Text.RegularExpressions;

namespace Town.Archive;

public sealed partial record Entry(DateTimeOffset At, string Action, string Subject)
{
    [GeneratedRegex("^[A-Z][a-z]+$")]
    private static partial Regex ClerkName();

    internal static DateTimeOffset Stamp(DateOnly day, string time)
    {
        var clock = TimeOnly.ParseExact(time, "HH:mm:ss", CultureInfo.InvariantCulture);
        return new DateTimeOffset(day.ToDateTime(clock), TimeSpan.Zero);
    }

    internal static Entry Parse(DateOnly day, string line)
    {
        var parts = line.Split((char[]?)null, StringSplitOptions.RemoveEmptyEntries);
        if (parts.Length < 2 || parts.Length != (parts[1] == "OFF" ? 2 : 3))
        {
            throw new ArgumentException($"Expected a time, command and operand (OFF has no operand): {line}");
        }
        if (parts[1] == "SHIFT" && !ClerkName().IsMatch(parts[2]))
        {
            throw new ArgumentException("Expected a clerk's name, e.g. Ivy");
        }
        return new Entry(Stamp(day, parts[0]), parts[1], parts.Length == 3 ? parts[2] : "");
    }
}
