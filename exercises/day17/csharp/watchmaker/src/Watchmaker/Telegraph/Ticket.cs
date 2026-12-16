namespace Town.Telegraph;

public sealed record Ticket(string Line, string Code, string Level, DateTimeOffset At)
{
    public string Punch() => $"{Line}/{Code}/{Level[0]}/{At.ToUnixTimeSeconds()}";
}
