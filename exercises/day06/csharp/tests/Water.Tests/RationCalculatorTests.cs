public class RationCalculatorTests
{
    private static readonly Workshop ToyAssembly = new("Toy Assembly", WorkshopKind.Assembly, 2000);

    [Fact]
    public void A_day_shift_elf_gets_3_litres()
    {
        var pip = new Elf("Pip", "Toy Assembly", Role.Craftsperson, Shift.Day);

        Assert.Equal(3.0m, RationCalculator.DailyRationLitres(pip, ToyAssembly, 1800));
    }
    
    [Fact]
    public void A_night_shift_elf_gets_4_5_litres()
    {
        var pip = new Elf("Pip", "Toy Assembly", Role.Craftsperson, Shift.Night);

        Assert.Equal(4.5m, RationCalculator.DailyRationLitres(pip, ToyAssembly, 1800));
    }
}