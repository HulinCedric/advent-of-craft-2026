using Town.Bell;
using Town.Clock;
using Town.Desk;
using Town.Dispatch;
using Town.History;
using Town.Intake;
using Town.Maintenance;
using Town.Registry;
using Town.Rota;

namespace Town;

public sealed class ControlRoom
{
    private readonly IncidentBook _book;
    private readonly Painter _painter;
    private readonly Switchboard _switchboard;
    private readonly DutyCheck _duty;

    public ControlRoom() : this(Settings.Load(), StationRegistry.Load())
    {
    }

    internal ControlRoom(Settings settings, StationRegistry registry)
    {
        _book = new IncidentBook(registry);
        var roster = new Roster();
        var permits = new PermitOffice(settings.Duration("permit.length"));
        var receiver = new Receiver(_book, registry);
        var bell = new BellTower(roster, new Escalation(settings.Duration("watch.unsigned.red")), registry, settings);
        var board = new Board(_book, roster, new Suppression(permits, new Topology(registry), _book), bell);
        _painter = new Painter(board, new Beat(settings.Duration("board.refresh")));
        _duty = new DutyCheck(Rota.Rota.Load(settings.Text("rota.file")));
        _book.OnOpening(new Telegraph.Telegraph(settings, registry).Send);

        _switchboard = new Switchboard()
            .On("SHIFT", (at, name) => { roster.HandOverTo(name); _duty.SignedIn(at, name); })
            .On("OFF", (at, _) => { roster.StandDown(); _duty.LeftDesk(at); })
            .On("WORK", (at, station) => permits.Issue(Stations.Named(station), at))
            .On("END", (_, station) => permits.Withdraw(Stations.Named(station)))
            .On("ACK", (at, station) => _book.Sign(Stations.Named(station), at));
        foreach (var kind in Enum.GetValues<Kind>())
        {
            _switchboard.On(kind.ToString().ToUpperInvariant(),
                (at, station) => receiver.Receive(new Signal(at, Stations.Named(station), kind)));
        }
    }

    public void Accept(DateTimeOffset time, string action, string subject)
    {
        _painter.Before(time);
        _switchboard.Route(time, action, subject);
    }

    public IReadOnlyList<Tile> Screen(DateTimeOffset at) => _painter.At(at).Tiles;

    public IReadOnlyList<Alarm> Ledger() => _book.Ledger();

    public IReadOnlyList<string> DutyRemarks() => _duty.Remarks;
}
