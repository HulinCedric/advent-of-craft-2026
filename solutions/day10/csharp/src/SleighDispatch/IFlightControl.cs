namespace ChristmasTown.SleighDispatch;

public interface IFlightControl
{
    bool Clear(string callSign, Route route);
}
