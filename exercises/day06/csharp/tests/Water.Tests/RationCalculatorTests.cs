using FluentAssertions;
using static Water.Tests.Builders.ElfBuilder;

namespace Water.Tests;

public class RationCalculatorTests
{
    private static readonly Workshop ToyAssembly = new("Toy Assembly", WorkshopKind.Assembly, 2000);

    [Fact]
    public void A_day_shift_elf_gets_3_litres()
    {
        var elf = AnElf().OnADayShift().Build();

        RationCalculator.DailyRationLitres(elf, ToyAssembly, 1800).Should().Be(3.0m);
    }

    [Fact]
    public void A_night_shift_elf_gets_4_5_litres()
    {
        var elf = AnElf().OnANightShift().Build();

        RationCalculator.DailyRationLitres(elf, ToyAssembly, 1800).Should().Be(4.5m);
    }
}