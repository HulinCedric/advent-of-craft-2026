namespace ChristmasTown.SleighTeam;

public class ReindeerFitness(TimeProvider clock)
{
    private static readonly TimeSpan MaxFlightTime = TimeSpan.FromHours(8);
    private static readonly TimeSpan RestWindow = TimeSpan.FromHours(24);

    public bool CanFly(Reindeer reindeer) => reindeer.Healthy && !NeedsRest(reindeer);

    private bool NeedsRest(Reindeer reindeer) => FlightTimeInRestWindow(reindeer) > MaxFlightTime;

    private TimeSpan FlightTimeInRestWindow(Reindeer reindeer)
    {
        var now = clock.GetLocalNow().DateTime;
        var windowStart = now - RestWindow;
        return reindeer.Flights
            .Select(flight => flight.TimeWithin(windowStart, now))
            .Aggregate(TimeSpan.Zero, (total, time) => total + time);
    }
}
