using XmasTown.Domain;

namespace XmasTown.Application.Ports;

public interface IDistributeWater
{
    Task<IReadOnlyList<WaterAllocation>> ExecuteAsync(
        DistributionRequest request,
        CancellationToken cancellationToken);
}
