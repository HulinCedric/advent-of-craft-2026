using static XmasTown.Delivery.Tests.DestinationBuilder;
using static XmasTown.Delivery.Tests.GiftBuilder;

namespace XmasTown.Delivery.Tests;

public class DeliveryPlannerTests
{
    private readonly DeliveryLedger _ledger = new(new DateOnly(2026, 12, 24));
    private readonly DeliveryPlanner _planner;

    public DeliveryPlannerTests()
    {
        _planner = new DeliveryPlanner(_ledger);
    }

    [Fact]
    public void Sends_a_digital_gift_by_email()
    {
        _planner.ChooseDeliveryMethod(new Gift("G001", "E-book", 0, true), new Destination("Paris", 2400, false, false));

        Assert.Contains("2026-12-24;G001;EML", _ledger.Lines);
    }

    [Fact]
    public void Sends_a_light_gift_to_a_near_city_by_classic_sleigh()
    {
        Gift parcel = AParcel().Weighing(1200);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(120));

        Assert.Equal(LedgerLinesOf(parcel, "SLG", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Sends_a_gift_across_the_ocean_by_magic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

        Assert.NotNull(_ledger.FindLastCode("G003"));
        Assert.Contains("2026-12-24;G003;SLG_MAGIC", _ledger.Lines);
    }

    [Fact]
    public void Flies_a_parcel_under_1_kg_to_a_near_city_by_drone()
    {
        Gift parcel = AParcel().Weighing(600);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(120));

        Assert.Equal(LedgerLinesOf(parcel, "DRN", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Flies_a_parcel_of_999_g_to_Kiruna_at_exactly_500_km()
    {
        Gift parcel = AParcel().Weighing(999);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(500));

        Assert.Equal(LedgerLinesOf(parcel, "DRN", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Flies_a_parcel_of_0_g_by_drone()
    {
        Gift parcel = AParcel().Weighing(0);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(120));

        Assert.Equal(LedgerLinesOf(parcel, "DRN", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Keeps_the_classic_sleigh_for_a_parcel_of_exactly_1_kg()
    {
        Gift parcel = AParcel().Weighing(1000);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(120));

        Assert.Equal(LedgerLinesOf(parcel, "SLG", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Does_not_fly_a_digital_gift()
    {
        Gift gift = ADigitalGift().Weighing(600);

        _planner.ChooseDeliveryMethod(gift, ADestination().At(120));

        Assert.Equal(LedgerLinesOf(gift, "EML", "SLG", "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Does_not_fly_a_parcel_to_a_destination_that_is_not_near()
    {
        Gift parcel = AParcel().Weighing(600);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(501));

        Assert.Equal(LedgerLinesOf(parcel, "TRK_MAGIC"), _ledger.Lines);
    }

    [Fact]
    public void Flies_a_parcel_across_the_sea_and_adds_the_magic_sleigh()
    {
        Gift parcel = AParcel().Weighing(600);

        _planner.ChooseDeliveryMethod(parcel, ADestination().At(400).AcrossTheSea());

        Assert.Equal(LedgerLinesOf(parcel, "DRN", "SLG_MAGIC", "TRK_MAGIC"), _ledger.Lines);
    }

    private static string[] LedgerLinesOf(Gift gift, params string[] codes) =>
        [.. codes.Select(code => "2026-12-24;" + gift.Id + ";" + code)];
}
