using ChristmasTown.LoadingBay;

namespace SleighLoadingBay.Tests;

public class SleighLoadPrinterTests
{
    private static string Capture(IReadOnlyList<Gift> gifts)
    {
        var original = Console.Out;
        var buffer = new StringWriter();
        Console.SetOut(buffer);
        try
        {
            SleighLoadPrinter.PrintLoad(SleighLoad.From(gifts));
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
        var output = Capture([new Gift("train", 2.5), new Gift("bike", 12)]);

        Assert.Equal("train 2.5kg\nbike 12.0kg\nOK 14.5\n", output);
    }

    [Fact]
    public void ReportsOverloadAboveTheLimit()
    {
        var output = Capture([new Gift("piano", 300), new Gift("anvil", 201)]);

        Assert.Equal("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", output);
    }

    [Fact]
    public void ExactlyTheLimitIsStillOk()
    {
        var output = Capture([new Gift("piano", 500)]);

        Assert.Equal("piano 500.0kg\nOK 500.0\n", output);
    }
}
