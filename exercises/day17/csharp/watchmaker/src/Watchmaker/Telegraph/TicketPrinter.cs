namespace Town.Telegraph;

public sealed class TicketPrinter
{
    private readonly List<string> _tape = [];

    internal void Print(Ticket ticket) => _tape.Add(ticket.Punch());

    public IReadOnlyList<string> Tape => _tape.ToList();
}
