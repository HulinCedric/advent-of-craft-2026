using FluentAssertions;
using static SleighLoadingBay.Tests.Builders.GiftBuilder;
using static SleighLoadingBay.Tests.Builders.SleighLoadBuilder;

namespace SleighLoadingBay.Tests;

public class SleighLoadTests
{
    [Fact]
    public void TheTotalIsTheSumOfTheGifts()
    {
        var load = ASleighLoad().With(AGift().Weighing(2.5), AGift().Weighing(12)).Build();

        load.TotalKg().Should().Be(14.5);
    }

    [Fact]
    public void ALoadUnderTheLimitIsNotAnOverload()
    {
        var load = ASleighLoad().With(AGift().Weighing(2.5), AGift().Weighing(12)).Build();

        load.IsOverload().Should().BeFalse();
    }

    [Fact]
    public void ALoadAboveTheLimitIsAnOverload()
    {
        var load = ASleighLoad().With(AGift().Weighing(300), AGift().Weighing(201)).Build();

        load.IsOverload().Should().BeTrue();
    }

    [Fact]
    public void ALoadExactlyAtTheLimitIsNotAnOverload()
    {
        var load = ASleighLoad().With(AGift().Weighing(500)).Build();

        load.IsOverload().Should().BeFalse();
    }

    [Fact]
    public void ALoadAboveOneHundredKgPerReindeerIsAnOverload()
    {
        var load = ASleighLoad().PulledBy(3).With(AGift().Weighing(301)).Build();

        load.IsOverload().Should().BeTrue();
    }

    [Fact]
    public void ALoadExactlyAtOneHundredKgPerReindeerIsNotAnOverload()
    {
        var load = ASleighLoad().PulledBy(3).With(AGift().Weighing(300)).Build();

        load.IsOverload().Should().BeFalse();
    }
}
