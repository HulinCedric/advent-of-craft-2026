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
    public void Sends_a_parcel_under_1_kg_to_a_near_city_by_drone_instead_of_classic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G002", "Teddy bear", 600, false), new Destination("Rovaniemi", 120, false, false));

        Assert.Equal(new[] { "2026-12-24;G002;DRN", "2026-12-24;G002;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_parcel_of_999_g_to_a_near_city_by_drone()
    {
        _planner.ChooseDeliveryMethod(new Gift("G004", "Mittens", 999, false), new Destination("Tromsø", 380, false, false));

        Assert.Equal(new[] { "2026-12-24;G004;DRN", "2026-12-24;G004;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_parcel_of_1_kg_to_a_near_city_by_classic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G005", "Wooden train", 1000, false), new Destination("Rovaniemi", 120, false, false));

        Assert.Equal(new[] { "2026-12-24;G005;SLG", "2026-12-24;G005;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_parcel_under_1_kg_to_a_city_500_km_away_by_drone()
    {
        _planner.ChooseDeliveryMethod(new Gift("G006", "Teddy bear", 600, false), new Destination("Oulu", 500, false, false));

        Assert.Equal(new[] { "2026-12-24;G006;DRN", "2026-12-24;G006;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_parcel_under_1_kg_to_a_near_city_across_the_sea_by_drone_and_magic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G007", "Mittens", 400, false), new Destination("Stockholm", 450, true, false));

        Assert.Equal(
            new[] { "2026-12-24;G007;DRN", "2026-12-24;G007;SLG_MAGIC", "2026-12-24;G007;TRK_MAGIC" },
            _ledger.Lines);
    }

    [Fact]
    public void Never_sends_a_parcel_under_1_kg_to_a_far_city_by_drone()
    {
        _planner.ChooseDeliveryMethod(new Gift("G008", "Puzzle", 700, false), new Destination("Berlin", 2300, false, false));

        Assert.DoesNotContain("2026-12-24;G008;DRN", _ledger.Lines);
    }

    [Fact]
    public void Never_sends_a_digital_gift_by_drone()
    {
        _planner.ChooseDeliveryMethod(new Gift("G009", "E-book", 0, true), new Destination("Rovaniemi", 120, false, false));

        Assert.DoesNotContain("2026-12-24;G009;DRN", _ledger.Lines);
    }

    [Fact]
    public void Sends_a_gift_across_the_ocean_by_magic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G003", "Kite", 900, false), new Destination("Montréal", 4200, false, true));

        Assert.NotNull(_ledger.FindLastCode("G003"));
        Assert.Contains("2026-12-24;G003;SLG_MAGIC", _ledger.Lines);
    }
}
