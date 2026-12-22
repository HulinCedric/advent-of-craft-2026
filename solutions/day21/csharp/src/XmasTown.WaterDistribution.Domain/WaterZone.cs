namespace XmasTown.WaterDistribution.Domain;

public enum ZonePriority
{
    NonEssential = 0,
    RepairWorkshop = 1
}

public sealed record WaterZone(
    string Id,
    string Name,
    int RequestedLitres,
    ZonePriority Priority);

public sealed record WaterAllocation(
    string ZoneId,
    string ZoneName,
    int Litres,
    ZonePriority Priority);
