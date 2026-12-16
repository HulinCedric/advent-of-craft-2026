(string Shelf, int Count)[] night = [("ordinary", 2), ("combined", 1), ("boundary", 1), ("surprise", 1)];

if (args.Length > 1) throw new ArgumentException("Usage: dotnet run draw.cs [night number]");
var number = args.Length == 0 ? Random.Shared.Next(1_000_000) : long.Parse(args[0]);
var file = $"night-{number}.md";
if (File.Exists(file))
{
    Console.WriteLine($"Night {number} is already drawn. Read {file}.");
    return;
}
var shuffler = new Shuffler(number);
var page = new List<string>
{
    $"# Night {number}", "",
    "Five nights from Alberon's cupboard, replayed on today's board. One at a time, in this order.",
};
var drawn = 0;
foreach (var (shelf, count) in night)
{
    var reports = File.ReadAllLines(Path.Combine("archives", $"{shelf}.txt"))
        .Where(line => !string.IsNullOrWhiteSpace(line)).ToList();
    shuffler.Shuffle(reports);
    foreach (var report in reports.Take(count))
    {
        var board = report.LastIndexOf('|');
        page.AddRange(["", $"## {++drawn}", "", $"Logbook: `{report[..board].Trim()}`", $"Board: `{report[(board + 1)..].Trim()}`"]);
    }
}
File.WriteAllText(file, string.Join("\n", page) + "\n");
Console.WriteLine($"Night {number}. Read {file}.");

sealed class Shuffler(long seed)
{
    private const long Mask = (1L << 48) - 1;
    private long _seed = (seed ^ 0x5DEECE66DL) & Mask;

    private int Next()
    {
        _seed = unchecked(_seed * 0x5DEECE66DL + 0xBL) & Mask;
        return (int)(_seed >> 17);
    }

    private int Below(int bound)
    {
        if ((bound & -bound) == bound) return (int)((bound * (long)Next()) >> 31);
        while (true)
        {
            var bits = Next();
            var value = bits % bound;
            if (bits - value + (bound - 1) >= 0) return value;
        }
    }

    public void Shuffle(List<string> items)
    {
        for (var i = items.Count; i > 1; i--)
        {
            var j = Below(i);
            (items[i - 1], items[j]) = (items[j], items[i - 1]);
        }
    }
}
