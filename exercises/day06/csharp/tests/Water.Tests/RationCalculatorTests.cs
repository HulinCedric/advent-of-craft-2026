using FluentAssertions;
using Water.Tests.Builders;
using static Water.Tests.Builders.ElfBuilder;

namespace Water.Tests;

public class RationCalculatorTests
{
    private static readonly Workshop ToyAssembly = new("Toy Assembly", WorkshopKind.Assembly, 2000);

    [Fact]
    public void A_day_shift_elf_gets_3_litres() => WaterRationFor(AnElf().OnADayShift()).Should().Be(3.0m);

    [Fact]
    public void A_night_shift_elf_gets_4_5_litres() => WaterRationFor(AnElf().OnANightShift()).Should().Be(4.5m);

    private static decimal WaterRationFor(ElfBuilder builder)
        => RationCalculator.DailyRationLitres(builder.Build(), ToyAssembly, 1800);
}