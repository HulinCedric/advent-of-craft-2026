namespace XmasTown.Dashboard.Domain;

public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForSupplies(
        IReadOnlyList<ZoneSupply> supplies) =>
        supplies.Select(supply => new Notification(
            supply.Zone,
            supply.Litres,
            supply.Priority)).ToArray();
}

public sealed record ZoneSupply(string Zone, int Litres, string Priority);

public sealed record Notification(string Zone, int Litres, string Priority);
