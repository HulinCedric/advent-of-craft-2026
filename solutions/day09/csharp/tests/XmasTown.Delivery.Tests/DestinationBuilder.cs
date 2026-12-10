namespace XmasTown.Delivery.Tests;

public sealed class DestinationBuilder
{
    private int _distanceKm = 120;
    private bool _crossesSea;
    private bool _crossesOcean;

    public static DestinationBuilder ADestination() => new();

    public DestinationBuilder At(int distanceKm)
    {
        _distanceKm = distanceKm;
        return this;
    }

    public DestinationBuilder AcrossTheSea()
    {
        _crossesSea = true;
        return this;
    }

    public DestinationBuilder AcrossTheOcean()
    {
        _crossesOcean = true;
        return this;
    }

    public Destination Build() => new("City", _distanceKm, _crossesSea, _crossesOcean);

    public static implicit operator Destination(DestinationBuilder builder) => builder.Build();
}
