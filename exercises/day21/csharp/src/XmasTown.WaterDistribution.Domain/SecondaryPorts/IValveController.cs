namespace XmasTown.WaterDistribution.Domain.SecondaryPorts;

public interface IValveController
{
    Task ApplyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
