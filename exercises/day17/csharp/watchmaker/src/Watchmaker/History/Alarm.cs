namespace Town.History;

public sealed class Alarm
{
    internal Alarm(Station station, Level level, DateTimeOffset openedAt)
    {
        Station = station;
        Level = level;
        OpenedAt = openedAt;
        if (level == Level.Red) RedSince = openedAt;
    }

    public Station Station { get; }
    public Level Level { get; private set; }
    public DateTimeOffset OpenedAt { get; }
    public DateTimeOffset? RedSince { get; private set; }
    public Signature? Signature { get; private set; }
    public DateTimeOffset? ClosedAt { get; private set; }

    internal void Raise(Level incoming, DateTimeOffset at)
    {
        if (Level == Level.Yellow && incoming == Level.Red)
        {
            Level = Level.Red;
            RedSince = at;
            Signature = null;
        }
    }

    internal void Sign(Signature signature) => Signature = signature;

    internal void Close(DateTimeOffset at) => ClosedAt = at;

    public bool IsOpen => ClosedAt is null;

    public bool IsSigned(DateTimeOffset now) => Signature is not null && Signature.Holds(now);

    public bool NeverSigned => Signature is null;
}
