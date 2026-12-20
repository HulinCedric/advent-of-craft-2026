using XmasTown.Dashboard.Adapters;
using XmasTown.WaterDistribution.Domain;

namespace XmasTown.Tests;

public sealed class ConsoleDashboardNotifierTests
{
    [Fact]
    public async Task Writes_one_notification_per_allocation_with_its_priority()
    {
        var output = new StringWriter();
        var notifier = new ConsoleDashboardNotifier(output);

        await notifier.NotifyAsync(
            [
                new WaterAllocation("kitchen", "Cuisine", 15, ZonePriority.NonEssential),
                new WaterAllocation("network-repair", "Réparation", 5, ZonePriority.RepairWorkshop)
            ],
            CancellationToken.None);

        Assert.Equal(
            "Tableau de bord : Cuisine, 15 L (NonEssential)"
                + Environment.NewLine
                + "Tableau de bord : Réparation, 5 L (RepairWorkshop)"
                + Environment.NewLine,
            output.ToString());
    }
}
