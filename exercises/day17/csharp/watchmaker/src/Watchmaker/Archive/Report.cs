using System.Globalization;
using System.Text.RegularExpressions;

namespace Town.Archive;

public sealed partial record Report(string Id, Station Station, IReadOnlyList<Entry> Events, DateTimeOffset Observation)
{
    [GeneratedRegex(@"\s*\|\s*")]
    private static partial Regex Pipe();

    public static Report Parse(string line)
    {
        var fields = Pipe().Split(line.Trim());
        if (fields.Length != 4) throw new ArgumentException("Expected date | station | events | observation");
        var day = DateOnly.ParseExact(fields[0], "yyyy-MM-dd", CultureInfo.InvariantCulture);
        var events = fields[2].Split(',').Select(entry => Entry.Parse(day, entry)).ToList();
        return new Report(fields[0], Stations.Named(fields[1]), events, Entry.Stamp(day, fields[3]));
    }

    public ControlRoom Run()
    {
        var room = new ControlRoom();
        var last = DateTimeOffset.MinValue;
        foreach (var entry in Events)
        {
            if (entry.At < last || entry.At > Observation)
            {
                throw new ArgumentException($"{Id}: check event order and observation time");
            }
            room.Accept(entry.At, entry.Action, entry.Subject);
            last = entry.At;
        }
        return room;
    }

    public string Replay() =>
        Run().Screen(Observation).FirstOrDefault(tile => tile.Station == Station)?.Label ?? "DARK";
}
