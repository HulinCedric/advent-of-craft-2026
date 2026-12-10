namespace XmasTown.Delivery;

public sealed record Gift(string Id, string Name, int WeightInGrams, bool IsDigital)
{
    public const int ClassicSleighWeightLimitInGrams = 30_000;

    public bool FitsAClassicSleigh => WeightInGrams <= ClassicSleighWeightLimitInGrams;

    public const int DroneWeightLimitInGrams = 1_000;

    public bool FitsADrone => !IsDigital && WeightInGrams < DroneWeightLimitInGrams;
}
