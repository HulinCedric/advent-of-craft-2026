using XmasTown.Domain;

namespace XmasTown.Application.Ports;

public interface IValveController
{
    Task ApplyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
