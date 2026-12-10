using static XmasTown.Delivery.Tests.DestinationBuilder;

namespace XmasTown.Delivery.Tests;

public class KirunaTests
{
    [Fact]
    public void Loads_a_sleigh_for_a_parcel_to_Kiruna_at_exactly_500_km()
    {
        var ledger = new DeliveryLedger(new DateOnly(2026, 12, 24));
        var planner = new DeliveryPlanner(ledger);

        planner.ChooseDeliveryMethod(new Gift("G042", "Wooden train", 1200, false), new Destination("Kiruna", 500, false, false));

        Assert.Equal(new[] { "2026-12-24;G042;SLG", "2026-12-24;G042;TRK_MAGIC" }, ledger.Lines);
    }

    [Fact]
    public void Destination_IsNear_keeps_the_Workshop_Map_limit()
    {
        Assert.False(new Destination("Kiruna", 500, false, false).IsNear());
    }

    [Fact]
    public void Kiruna_is_near_for_deliveries()
    {
        Assert.True(ADestination().At(500).Build().IsNearForDeliveries);
    }
}
