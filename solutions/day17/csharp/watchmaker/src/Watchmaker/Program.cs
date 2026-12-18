using Town;
using Town.Archive;
using Town.History;

var options = args.ToList();
var ledger = options.Remove("--ledger");
if (options.Count != 1)
{
    throw new ArgumentException("Use Watchmaker <file> or \"<report>\", optionally with --ledger");
}
var source = options[0];
var lines = source.Contains('|') ? [source] : File.ReadAllLines(source);
foreach (var line in lines)
{
    if (string.IsNullOrWhiteSpace(line) || line.StartsWith('#')) continue;
    var report = Report.Parse(line);
    Console.WriteLine($"{report.Id}  {report.Station.Label()}  {report.Replay()}");
    if (ledger) LedgerExport.Write(report.Run().Ledger(), Console.Out);
}
