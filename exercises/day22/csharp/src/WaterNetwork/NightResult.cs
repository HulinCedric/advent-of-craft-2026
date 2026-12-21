namespace XmasTown.Water;

public sealed record NightResult(IReadOnlyDictionary<Consumer, int> Deliveries, int RemainingLitres)
{
    public int Delivered(Consumer consumer) => Deliveries.GetValueOrDefault(consumer);

    public int TotalDelivered => Deliveries.Values.Sum();
}
