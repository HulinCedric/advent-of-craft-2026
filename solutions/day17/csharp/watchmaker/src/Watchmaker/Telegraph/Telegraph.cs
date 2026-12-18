using Town.History;
using Town.Registry;

namespace Town.Telegraph;

public sealed class Telegraph(Settings settings, StationRegistry registry)
{
    private readonly bool _enabled = settings.Flag("telegraph.enabled");
    private readonly string _line = settings.Text("telegraph.line");

    public TicketPrinter Printer { get; } = new();

    public void Send(Alarm alarm)
    {
        if (!_enabled) return;
        var code = registry.Profile(alarm.Station).Code;
        Printer.Print(new Ticket(_line, code, alarm.Level.ToString().ToUpperInvariant(), alarm.OpenedAt));
    }
}
