using XmasTown.Dashboard.Domain;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.Dashboard.Adapters;

public sealed class ConsoleDashboardNotifier(TextWriter output) : IDashboardNotifier
{
    private readonly AllocationNotificationPolicy policy = new();

    public Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        foreach (var notification in policy.ForAllocations(allocations))
        {
            output.WriteLine(
                $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
        }

        return Task.CompletedTask;
    }
}
