using XmasTown.WaterDistribution.Application.PrimaryPorts;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.WaterDistribution.Application;

public sealed class DistributeWaterService(
    IZoneRepository zones,
    IAllocationRepository allocationRepository,
    IValveController valves,
    IDashboardNotifier dashboard) : IDistributeWater
{
    public async Task<IReadOnlyList<WaterAllocation>> ExecuteAsync(
        DistributionRequest request,
        CancellationToken cancellationToken)
    {
        var candidates = await zones.ListZonesAsync(cancellationToken);
        var allocations = DistributionRule.Plan(candidates, request.AvailableLitres);

        await allocationRepository.SaveAllocationsAsync(allocations, cancellationToken);
        await valves.ApplyAsync(allocations, cancellationToken);
        await dashboard.NotifyAsync(allocations, cancellationToken);

        return allocations;
    }
}
