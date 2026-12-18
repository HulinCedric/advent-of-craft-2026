namespace Town.Desk;

public sealed class Roster
{
    public string? Clerk { get; private set; }

    public void HandOverTo(string name) => Clerk = name;

    public void StandDown() => Clerk = null;

    public bool DeskEmpty => Clerk is null;
}
