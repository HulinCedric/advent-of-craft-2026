using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.WaterDistribution.Persistence;

public sealed class SqlAllocationRepository(WaterTownDbContext db) : IAllocationRepository
{
    public async Task SaveAllocationsAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        db.Allocations.AddRange(allocations.Select(allocation => new AllocationRow
        {
            ZoneId = allocation.ZoneId,
            ZoneName = allocation.ZoneName,
            Litres = allocation.Litres,
            Priority = (int)allocation.Priority
        }));

        await db.SaveChangesAsync(cancellationToken);
    }
}
