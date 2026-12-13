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
    public void Flies_a_light_parcel_to_a_near_city_by_drone_instead_of_classic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G002", "Teddy bear", 600, false), new Destination("Rovaniemi", 120, false, false));

        Assert.Contains("2026-12-24;G002;DRN", _ledger.Lines);
        Assert.DoesNotContain("2026-12-24;G002;SLG", _ledger.Lines);
    }

    [Fact]
    public void Flies_a_999_g_parcel_to_Kiruna_at_exactly_500_km_by_drone()
    {
        _planner.ChooseDeliveryMethod(new Gift("G007", "Snow globe", 999, false), new Destination("Kiruna", 500, false, false));

        Assert.Contains("2026-12-24;G007;DRN", _ledger.Lines);
        Assert.DoesNotContain("2026-12-24;G007;SLG", _ledger.Lines);
    }

    [Fact]
    public void Flies_no_drone_to_a_city_501_km_away()
    {
        _planner.ChooseDeliveryMethod(new Gift("G008", "Snow globe", 999, false), new Destination("Luleå", 501, false, false));

        Assert.DoesNotContain("2026-12-24;G008;DRN", _ledger.Lines);
    }

    [Fact]
    public void Flies_no_drone_for_a_digital_gift_to_a_near_city()
    {
        _planner.ChooseDeliveryMethod(new Gift("G009", "E-book", 0, true), new Destination("Rovaniemi", 120, false, false));

        Assert.DoesNotContain("2026-12-24;G009;DRN", _ledger.Lines);
    }

    [Fact]
    public void Sends_a_1_kg_parcel_to_a_near_city_by_classic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G004", "Wooden train", 1000, false), new Destination("Rovaniemi", 120, false, false));

        Assert.Contains("2026-12-24;G004;SLG", _ledger.Lines);
    }

    [Fact]
    public void Sends_a_parcel_to_Kiruna_at_exactly_500_km_by_classic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G005", "Wooden train", 1200, false), new Destination("Kiruna", 500, false, false));

        Assert.Contains("2026-12-24;G005;SLG", _ledger.Lines);
    }

    [Fact]
    public void Sends_no_classic_sleigh_to_a_city_501_km_away()
    {
        _planner.ChooseDeliveryMethod(new Gift("G006", "Wooden train", 1200, false), new Destination("Luleå", 501, false, false));

        Assert.DoesNotContain("2026-12-24;G006;SLG", _ledger.Lines);
    }

    [Fact]
    public void Sends_a_gift_across_the_ocean_by_magic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

        Assert.NotNull(_ledger.FindLastCode("G003"));
        Assert.Contains("2026-12-24;G003;SLG_MAGIC", _ledger.Lines);
    }
}
