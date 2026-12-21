namespace XmasTown.Water;

public sealed class ChristmasTown(IOptimizer optimizer)
{
    public NightResult Night(WaterNetwork network)
    {
        var proposals = optimizer.Recommend(network);
        return Distribution.Distribute(network.ReservoirLitres, proposals);
    }
}
