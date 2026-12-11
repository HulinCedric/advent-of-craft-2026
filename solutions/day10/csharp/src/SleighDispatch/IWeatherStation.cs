namespace ChristmasTown.SleighDispatch;

public interface IWeatherStation
{
    Forecast ForecastFor(Route route);
}
