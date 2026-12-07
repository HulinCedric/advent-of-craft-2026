using ChristmasTown.LoadingBay;
using SleighLoadingBay.Tests.Builders;
using static SleighLoadingBay.Tests.Builders.GiftBuilder;
using static SleighLoadingBay.Tests.Builders.SleighLoadBuilder;

namespace SleighLoadingBay.Tests;

public class SleighLoadPrinterTests
{
    private static string Capture(SleighLoadBuilder sleighLoad)
    {
        var original = Console.Out;
        var buffer = new StringWriter();
        Console.SetOut(buffer);
        try
        {
            SleighLoadPrinter.PrintLoad(sleighLoad.Build());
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
        var output = Capture(ASleighLoad().With(A("train").Weighing(2.5), A("bike").Weighing(12)));

        Assert.Equal("train 2.5kg\nbike 12.0kg\nOK 14.5\n", output);
    }

    [Fact]
    public void ReportsOverloadAboveTheLimit()
    {
        var output = Capture(ASleighLoad().With(A("piano").Weighing(300), A("anvil").Weighing(201)));

        Assert.Equal("piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n", output);
    }

    [Fact]
    public void ExactlyTheLimitIsStillOk()
    {
        var output = Capture(ASleighLoad().With(A("piano").Weighing(500)));

        Assert.Equal("piano 500.0kg\nOK 500.0\n", output);
    }
}
