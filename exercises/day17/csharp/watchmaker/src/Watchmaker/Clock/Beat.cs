namespace Town.Clock;

public sealed record Beat
{
    public Beat(TimeSpan period)
    {
        if (period <= TimeSpan.Zero || period.Ticks % TimeSpan.TicksPerSecond != 0)
        {
            throw new ArgumentException($"The beat must be a whole number of seconds: {period}");
        }
        Period = period;
    }

    public TimeSpan Period { get; }

    public DateTimeOffset AtOrBefore(DateTimeOffset at)
    {
        var seconds = at.ToUnixTimeSeconds();
        var period = (long)Period.TotalSeconds;
        return DateTimeOffset.FromUnixTimeSeconds(seconds - ((seconds % period) + period) % period);
    }

    public DateTimeOffset Before(DateTimeOffset at)
    {
        var mark = AtOrBefore(at);
        return mark == at ? mark - Period : mark;
    }
}
