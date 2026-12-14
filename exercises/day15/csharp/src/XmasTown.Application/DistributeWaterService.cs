using XmasTown.Application.Ports;
using XmasTown.Domain;

namespace XmasTown.Application;

public sealed class DistributeWaterService(
    IZoneRepository zones,
    IValveController valves,
    IDashboardNotifier dashboard) : IDistributeWater
{
    public async Task<IReadOnlyList<WaterAllocation>> ExecuteAsync(
        DistributionRequest request,
        CancellationToken cancellationToken)
    {
        var candidates = await zones.ListDemandingZonesAsync(cancellationToken);
        var allocations = DistributionRule.Plan(candidates, request.AvailableLitres);

        await zones.SaveAllocationsAsync(allocations, cancellationToken);
        await valves.ApplyAsync(allocations, cancellationToken);
        await dashboard.NotifyAsync(allocations, cancellationToken);

        return allocations;
    }
}
