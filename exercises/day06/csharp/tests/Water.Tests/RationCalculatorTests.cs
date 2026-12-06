using FluentAssertions;
using Water.Tests.Builders;
using static Water.Tests.Builders.ElfBuilder;
using static Water.Tests.Builders.WorkshopBuilder;

namespace Water.Tests;

public class RationCalculatorTests
{
    [Fact]
    public void A_day_shift_elf_gets_3_litres() => WaterRationFor(AnElf().OnTheDayShift()).Should().Be(3.0m);

    [Fact]
    public void A_night_shift_elf_gets_4_5_litres() => WaterRationFor(AnElf().OnTheNightShift()).Should().Be(4.5m);

    [Theory]
    [InlineData(Shift.Day,   600, 3.0, "nobody is reduced at 30% of the tank")]
    [InlineData(Shift.Day,   400, 2.0, "a ration is reduced in proportion under 30% of the tank")]
    [InlineData(Shift.Night, 400, 3.0, "the night bonus is reduced too")]
    [InlineData(Shift.Day,    60, 1.5, "an elf never gets less than the medical minimum")]
    [InlineData(Shift.Day,     0, 1.5, "an elf still gets the medical minimum from an empty tank")]
    public void Reduce_the_ration_when_the_stock_is_low(Shift shift, int stockLitres, decimal litres, string rule)
        => WaterRationFor(AnElf().OnThe(shift), ToyAssembly().WithAStockOf(stockLitres))
            .Should().Be(litres, because: rule);

    [Fact]
    public void A_forge_elf_is_never_reduced()
        => WaterRationFor(AnElf().OnTheDayShift(), TheForge().WithAStockOf(100)).Should().Be(3.0m);

    [Fact]
    public void A_forge_elf_keeps_the_night_bonus() =>
        WaterRationFor(AnElf().OnTheNightShift(), TheForge().WithAStockOf(100)).Should().Be(4.5m);

    private static decimal WaterRationFor(ElfBuilder elf) => WaterRationFor(elf, ToyAssembly());

    private static decimal WaterRationFor(ElfBuilder elf, WorkshopBuilder workshop)
        => RationCalculator.DailyRationLitres(elf.Build(), workshop.Build(), workshop.Stock);
}
