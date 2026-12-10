namespace XmasTown.Delivery;

public sealed record Destination(string City, int DistanceKm, bool CrossesSea, bool CrossesOcean)
{
    public const int NearForDeliveriesLimitKm = 500;

    public bool IsNearForDeliveries => DistanceKm <= NearForDeliveriesLimitKm;

    public bool CrossesWater => CrossesSea || CrossesOcean;

    public bool IsNear()
    {
        return DistanceKm < 500;
    }
}
