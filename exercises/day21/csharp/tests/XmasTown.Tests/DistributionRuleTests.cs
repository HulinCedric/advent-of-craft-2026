using XmasTown.WaterDistribution.Domain;

namespace XmasTown.Tests;

public sealed class DistributionRuleTests
{
    [Fact]
    public void Serves_the_repair_workshop_first_whatever_the_order_of_the_zones()
    {
        var zones = new[]
        {
            new WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential),
            new WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop)
        };

        var allocations = DistributionRule.Plan(zones, 25);

        Assert.Equal(
            [("network-repair", 20), ("decorations", 5)],
            allocations.Select(allocation => (allocation.ZoneId, allocation.Litres)));
    }

    [Fact]
    public void Stops_allocating_when_the_water_runs_out()
    {
        var zones = new[]
        {
            new WaterZone("network-repair", "Réparation", 20, ZonePriority.RepairWorkshop),
            new WaterZone("decorations", "Décorations", 40, ZonePriority.NonEssential)
        };

        var allocations = DistributionRule.Plan(zones, 20);

        Assert.Equal(
            [("network-repair", 20)],
            allocations.Select(allocation => (allocation.ZoneId, allocation.Litres)));
    }
}
