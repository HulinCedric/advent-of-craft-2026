using XmasTown.WaterDistribution.Domain;

namespace XmasTown.Dashboard.Domain;

public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForAllocations(
        IReadOnlyList<WaterAllocation> allocations) =>
        allocations.Select(allocation => new Notification(
            allocation.ZoneName,
            allocation.Litres,
            allocation.Priority.ToString())).ToArray();
}

public sealed record Notification(string Zone, int Litres, string Priority);
