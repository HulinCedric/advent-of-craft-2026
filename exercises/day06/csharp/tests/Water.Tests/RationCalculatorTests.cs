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

    [Fact]
    public void A_day_shift_ration_is_reduced_in_proportion_under_30_percent_of_the_tank()
        => WaterRationFor(AnElf().OnTheDayShift(), ToyAssembly().WithAStockOf(400)).Should().Be(2.0m);

    [Fact]
    public void Nobody_is_reduced_while_the_stock_is_at_30_percent_of_the_tank()
        => WaterRationFor(AnElf().OnTheDayShift(), ToyAssembly().WithAStockOf(600)).Should().Be(3.0m);

    [Fact]
    public void A_night_shift_ration_is_reduced_with_its_night_bonus_under_30_percent_of_the_tank()
        => WaterRationFor(AnElf().OnTheNightShift(), ToyAssembly().WithAStockOf(400)).Should().Be(3.0m);

    [Fact]
    public void An_elf_never_gets_less_than_1_5_litres()
        => WaterRationFor(AnElf().OnTheDayShift(), ToyAssembly().WithAStockOf(60)).Should().Be(1.5m);

    [Fact]
    public void An_elf_still_gets_1_5_litres_from_an_empty_tank()
        => WaterRationFor(AnElf().OnTheDayShift(), ToyAssembly().WithAnEmptyTank()).Should().Be(1.5m);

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
