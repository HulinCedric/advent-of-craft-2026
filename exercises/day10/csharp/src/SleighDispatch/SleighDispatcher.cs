namespace ChristmasTown.SleighDispatch;

public class SleighDispatcher(IWeatherStation weather, IFlightControl control, IDepartureBoard board)
{
    internal const int MaxLoadKg = 1_200;
    internal const int MinReindeer = 8;

    public bool Dispatch(Sleigh sleigh)
    {
        if (sleigh.LoadKg > MaxLoadKg)
        {
            return false;
        }

        var forecast = weather.ForecastFor(sleigh.Route);
        if (forecast.Stormy)
        {
            return false;
        }

        var reindeerNeeded = forecast.Foggy ? MinReindeer + 1 : MinReindeer;
        if (sleigh.Reindeer < reindeerNeeded)
        {
            return false;
        }

        var cleared = control.Clear(sleigh.CallSign, sleigh.Route);
        if (cleared)
        {
            board.Announce(sleigh.CallSign, sleigh.Route);
        }
        return cleared;
    }
}
