using ChristmasTown.LoadingBay;

namespace SleighLoadingBay.Tests;

public class SleighLoadTests
{
    private const int FiveReindeer = 5;

    private static string Capture(IReadOnlyList<Gift> gifts, int reindeerCount)
    {
        var original = Console.Out;
        var buffer = new StringWriter();
        Console.SetOut(buffer);
        try
        {
            SleighLoad.PrintLoad(gifts, reindeerCount);
        }
        finally
        {
            Console.SetOut(original);
        }
        return buffer.ToString().Replace("\r\n", "\n");
    }

    [Fact]
    public void ListsEachGiftThenReportsOk()
    {
        var output = Capture([new Gift("train", 2.5), new Gift("bike", 12)], FiveReindeer);

        Assert.Equal("train 2.5kg\nbike 12.0kg\nOK 14.5\n", output);
    }

    [Fact]
    public void ReportsOverloadAboveTheLimit()
    {
        var output = Capture([new Gift("piano", 300), new Gift("anvil", 201)], FiveReindeer);

        Assert.Equal("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", output);
    }

    [Fact]
    public void ExactlyTheLimitIsStillOk()
    {
        var output = Capture([new Gift("piano", 500)], FiveReindeer);

        Assert.Equal("piano 500.0kg\nOK 500.0\n", output);
    }

    [Fact]
    public void TheLimitGrowsWithTheTeam()
    {
        var output = Capture([new Gift("piano", 600)], 9);

        Assert.Equal("piano 600.0kg\nOK 600.0\n", output);
    }

    [Fact]
    public void ASmallTeamOverloadsSooner()
    {
        var output = Capture([new Gift("piano", 400)], 3);

        Assert.Equal("piano 400.0kg\nOVERLOAD\n", output);
    }
}
