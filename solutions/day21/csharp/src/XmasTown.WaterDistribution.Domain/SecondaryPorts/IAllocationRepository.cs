namespace XmasTown.WaterDistribution.Domain.SecondaryPorts;

public interface IAllocationRepository
{
    Task SaveAllocationsAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
