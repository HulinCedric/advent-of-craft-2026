namespace Town.Intake;

public enum Kind
{
    Watch, Trip, Clear
}

public sealed record Signal(DateTimeOffset At, Station Station, Kind Kind);
