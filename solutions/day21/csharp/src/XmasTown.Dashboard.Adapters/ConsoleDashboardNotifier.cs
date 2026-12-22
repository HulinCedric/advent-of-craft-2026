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
        var supplies = allocations
            .Select(allocation => new ZoneSupply(
                allocation.ZoneName,
                allocation.Litres,
                allocation.Priority.ToString()))
            .ToArray();

        foreach (var notification in policy.ForSupplies(supplies))
        {
            output.WriteLine(
                $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
        }

        return Task.CompletedTask;
    }
}
