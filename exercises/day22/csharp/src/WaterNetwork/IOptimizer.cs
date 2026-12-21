namespace XmasTown.Water;

public interface IOptimizer
{
    IReadOnlyList<AllocationProposal> Recommend(WaterNetwork network);
}
