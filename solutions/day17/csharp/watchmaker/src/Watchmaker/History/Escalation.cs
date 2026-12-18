namespace Town.History;

public sealed class Escalation(TimeSpan patience)
{
    public bool Due(Alarm alarm, DateTimeOffset now)
    {
        if (alarm.Level != Level.Red || !alarm.NeverSigned) return false;
        return alarm.RedSince is { } since && now > since + patience;
    }
}
