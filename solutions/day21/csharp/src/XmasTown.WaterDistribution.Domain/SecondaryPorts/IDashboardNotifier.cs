namespace XmasTown.WaterDistribution.Domain.SecondaryPorts;

public interface IDashboardNotifier
{
    Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken);
}
