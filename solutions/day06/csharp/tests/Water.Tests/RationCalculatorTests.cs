// One test per rule of the missing-specs report, with its source.
public class RationCalculatorTests
{
    static readonly Workshop ToyAssembly = new("Toy Assembly", WorkshopKind.Assembly, 2000);
    static readonly Workshop Forge = new("Forge", WorkshopKind.Forge, 5000);

    static Elf Elf(Role role, Shift shift, Workshop workshop) => new("Any", workshop.Name, role, shift);

    static decimal Ration(Role role, Shift shift, int stock, Workshop? workshop = null)
    {
        workshop ??= ToyAssembly;
        return RationCalculator.DailyRationLitres(Elf(role, shift, workshop), workshop, new Tank(workshop.CapacityLitres, stock));
    }

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    [Fact]
    public void A_craftsperson_gets_3_litres_per_shift() =>
        Assert.Equal(3.0m, Ration(Role.Craftsperson, Shift.Day, 1800));

    // Ticket WATER-214, thread 1 (Hazel, 8 Oct 07:12)
    [Fact]
    public void The_night_shift_gets_50_percent_more() =>
        Assert.Equal(4.5m, Ration(Role.Craftsperson, Shift.Night, 1800));

    // Thread 1 (Hazel, 8 Oct 07:12): 2 L, the night bonus applies too
    [Theory]
    [InlineData(Shift.Day, 2.0)]
    [InlineData(Shift.Night, 3.0)]
    public void An_apprentice_gets_2_litres_per_shift(Shift shift, decimal expected) =>
        Assert.Equal(expected, Ration(Role.Apprentice, shift, 1800));

    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    [Fact]
    public void No_reduction_at_30_percent_of_capacity_or_above() =>
        Assert.Equal(3.0m, Ration(Role.Craftsperson, Shift.Day, 600));

    // Thread 1 (Hazel, 8 Oct 07:12): proportional, half the ration at 15%
    [Fact]
    public void Below_30_percent_the_ration_is_reduced_proportionally() =>
        Assert.Equal(2.2m, Ration(Role.Craftsperson, Shift.Night, 300));

    // Thread 1 (Hazel, 8 Oct 09:05): bonus first, then the reduction
    [Fact]
    public void The_night_bonus_is_reduced_too() =>
        Assert.Equal(2.2m, Ration(Role.Craftsperson, Shift.Night, 300));

    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    [Theory]
    [InlineData(60)]
    [InlineData(0)]
    public void Never_below_the_survival_floor(int stock) =>
        Assert.Equal(1.5m, Ration(Role.Craftsperson, Shift.Day, stock));

    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    [Theory]
    [InlineData(Shift.Day, 3.0)]
    [InlineData(Shift.Night, 4.5)]
    public void The_forge_is_exempt_from_the_reduction(Shift shift, decimal expected) =>
        Assert.Equal(expected, Ration(Role.Craftsperson, shift, 100, Forge));

    // Thread 2 (Alberon, 10 Oct 09:15): always down to one tenth, not to the nearest (Santa asked, refused)
    [Fact]
    public void Rounded_down_to_one_tenth_of_a_litre() =>
        Assert.Equal(2.9m, Ration(Role.Craftsperson, Shift.Day, 299, new Workshop("Packing Hall", WorkshopKind.Packing, 1000)));

    // Thread 2 (Alberon, 10 Oct 09:15): broken sensors, an error, not a guess
    [Fact]
    public void A_negative_stock_is_refused() =>
        Assert.Throws<ArgumentException>(() => Ration(Role.Craftsperson, Shift.Day, -5));
}
