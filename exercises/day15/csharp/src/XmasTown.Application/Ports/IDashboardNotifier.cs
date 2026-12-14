using XmasTown.Domain;

namespace XmasTown.Application.Ports;

public interface IDashboardNotifier
{
    Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
