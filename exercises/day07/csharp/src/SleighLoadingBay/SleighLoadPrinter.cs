using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoadPrinter
{
    internal static void PrintLoad(SleighLoad sleighLoad)
    {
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

internal record SleighLoad(IReadOnlyList<Gift> Gifts, int Reindeer)
{
    private const double MaximumKgPerReindeer = 100;

    public static SleighLoad From(IReadOnlyList<Gift> gifts, int reindeer) => new(gifts, reindeer);
    public double TotalKg() => Gifts.Sum(g => g.Kg);
    private double MaximumKg() => MaximumKgPerReindeer * Reindeer;
    public bool IsOverload() => TotalKg() > MaximumKg();
}