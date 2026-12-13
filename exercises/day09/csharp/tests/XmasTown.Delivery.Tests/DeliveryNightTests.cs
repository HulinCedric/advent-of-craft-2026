namespace XmasTown.Delivery.Tests;

public class DeliveryNightTests
{
    private readonly DeliveryLedger _ledger = new(new DateOnly(2026, 12, 24));
    private readonly DeliveryPlanner _planner;

    public DeliveryNightTests()
    {
        _planner = new DeliveryPlanner(_ledger);
    }

    [Fact]
    public void Writes_one_line_per_courier_used_for_each_gift_of_the_night()
    {
        _planner.ChooseDeliveryMethod(new Gift("G001", "Wooden train", 1200, false), new Destination("Rovaniemi", 120, false, false));
        _planner.ChooseDeliveryMethod(new Gift("G002", "Snow globe", 800, false), new Destination("Montréal", 4200, false, true));
        _planner.ChooseDeliveryMethod(new Gift("G003", "Video game", 0, true), null);
        _planner.ChooseDeliveryMethod(new Gift("G004", "Rocking horse", 32000, false), new Destination("Tromsø", 380, false, false));

        Assert.Equal(
            new[]
            {
                "2026-12-24;G001;SLG",
                "2026-12-24;G001;TRK_MAGIC",
                "2026-12-24;G002;SLG_MAGIC",
                "2026-12-24;G002;TRK_MAGIC",
                "2026-12-24;G003;EML",
                "2026-12-24;G003;TRK_MAGIC",
                "2026-12-24;G004;SLG_MAGIC",
                "2026-12-24;G004;TRK_MAGIC",
            },
            _ledger.Lines);
    }

    [Fact]
    public void Sends_a_gift_to_a_near_city_across_the_sea_by_classic_sleigh_and_magic_sleigh()
    {
        _planner.ChooseDeliveryMethod(new Gift("G005", "Board game", 1500, false), new Destination("Stockholm", 450, true, false));

        Assert.Equal(
            new[] { "2026-12-24;G005;SLG", "2026-12-24;G005;SLG_MAGIC", "2026-12-24;G005;TRK_MAGIC" },
            _ledger.Lines);
    }

    [Fact]
    public void Treats_a_city_500_km_away_as_near()
    {
        _planner.ChooseDeliveryMethod(new Gift("G006", "Sledge", 4000, false), new Destination("Oulu", 500, false, false));

        Assert.Equal(new[] { "2026-12-24;G006;SLG", "2026-12-24;G006;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_gift_to_a_far_city_over_land_by_magic_truck_only()
    {
        _planner.ChooseDeliveryMethod(new Gift("G007", "Puzzle", 700, false), new Destination("Berlin", 2300, false, false));

        Assert.Equal(new[] { "2026-12-24;G007;TRK_MAGIC" }, _ledger.Lines);
    }

    [Fact]
    public void Sends_a_digital_gift_to_a_near_city_by_email_classic_sleigh_and_magic_truck()
    {
        _planner.ChooseDeliveryMethod(new Gift("G008", "E-book", 0, true), new Destination("Rovaniemi", 120, false, false));

        Assert.Equal(
            new[] { "2026-12-24;G008;EML", "2026-12-24;G008;SLG", "2026-12-24;G008;TRK_MAGIC" },
            _ledger.Lines);
    }

    [Fact]
    public void Skips_a_gift_without_destination()
    {
        _planner.ChooseDeliveryMethod(new Gift("G009", "Scarf", 300, false), null);

        Assert.Empty(_ledger.Lines);
    }
}
