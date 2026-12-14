using XmasTown.Domain;

namespace XmasTown.Application.Ports;

public interface IZoneRepository
{
    Task<IReadOnlyList<WaterZone>> ListDemandingZonesAsync(
        CancellationToken cancellationToken);

    Task SaveAllocationsAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
