using FluentAssertions;
using Water.Tests.Builders;
using static Water.Tests.Builders.ElfBuilder;
using static Water.Tests.Builders.WorkshopBuilder;

namespace Water.Tests;

public class RationCalculatorTests
{
    [Fact]
    public void A_day_shift_elf_gets_3_litres() => WaterRationFor(AnElf().OnADayShift()).Should().Be(3.0m);

    [Fact]
    public void A_night_shift_elf_gets_4_5_litres() => WaterRationFor(AnElf().OnANightShift()).Should().Be(4.5m);

    private static decimal WaterRationFor(ElfBuilder elf) => WaterRationFor(elf, ToyAssembly());

    private static decimal WaterRationFor(ElfBuilder elf, WorkshopBuilder workshop) =>
        RationCalculator.DailyRationLitres(elf.Build(), workshop.Build(), workshop.Stock);
}
