namespace Town.History;

public sealed record Signature(DateTimeOffset At, TimeSpan Hold)
{
    public static readonly TimeSpan StandardHold = TimeSpan.FromMinutes(15);

    public DateTimeOffset Until => At + Hold;

    internal bool Holds(DateTimeOffset now) => now <= Until;
}
