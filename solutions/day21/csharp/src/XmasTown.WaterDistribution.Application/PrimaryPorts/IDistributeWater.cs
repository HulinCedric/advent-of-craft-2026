using XmasTown.WaterDistribution.Domain;

namespace XmasTown.WaterDistribution.Application.PrimaryPorts;

public interface IDistributeWater
{
    Task<IReadOnlyList<WaterAllocation>> ExecuteAsync(
        DistributionRequest request,
        CancellationToken cancellationToken);
}
