using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoadPrinter
{
    internal static void PrintLoad(IReadOnlyList<Gift> gifts)
    {
        var sleighLoad = SleighLoad.From(gifts);
        foreach (var g in sleighLoad.Gifts)
        {
            Console.WriteLine(g.Name + " " + Format(g.Kg) + "kg");
        }

        if (sleighLoad.IsOverload())
            Console.WriteLine("OVERLOAD");
        else
            Console.WriteLine("OK " + Format(sleighLoad.TotalKg()));
    }

    private static string Format(double value) => value.ToString("0.0###############", CultureInfo.InvariantCulture);
}

internal record SleighLoad(IReadOnlyList<Gift> Gifts)
{
    public static SleighLoad From(IReadOnlyList<Gift> gifts) => new(gifts);
    public double TotalKg() => Gifts.Sum(g => g.Kg);
    public bool IsOverload() => TotalKg() > 500;
}