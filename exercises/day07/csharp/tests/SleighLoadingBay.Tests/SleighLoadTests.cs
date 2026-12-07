using ChristmasTown.LoadingBay;
using FluentAssertions;

namespace SleighLoadingBay.Tests;

public class SleighLoadTests
{
    [Fact]
    public void TheTotalIsTheSumOfTheGifts()
    {
        var load = SleighLoad.From([new Gift("train", 2.5), new Gift("bike", 12)]);

        load.TotalKg().Should().Be(14.5);
    }

    [Fact]
    public void ALoadUnderTheLimitIsNotAnOverload()
    {
        var load = SleighLoad.From([new Gift("train", 2.5), new Gift("bike", 12)]);

        load.IsOverload().Should().BeFalse();
    }

    [Fact]
    public void ALoadAboveTheLimitIsAnOverload()
    {
        var load = SleighLoad.From([new Gift("piano", 300), new Gift("anvil", 201)]);

        load.IsOverload().Should().BeTrue();
    }

    [Fact]
    public void ALoadExactlyAtTheLimitIsNotAnOverload()
    {
        var load = SleighLoad.From([new Gift("piano", 500)]);

        load.IsOverload().Should().BeFalse();
    }
}
