namespace ChristmasTown.SleighDispatch;

public record Forecast(bool Stormy, bool Foggy)
{
    public static Forecast Clear() => new(false, false);

    public static Forecast Storm() => new(true, false);

    public static Forecast Fog() => new(false, true);
}
