using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoad
{
    internal const double LimitPerReindeerKg = 100;

    internal static double TotalWeight(IReadOnlyList<Gift> gifts) => gifts.Sum(g => g.Kg);

    internal static bool IsOverloaded(double totalKg, int reindeerCount) =>
        totalKg > LimitPerReindeerKg * reindeerCount;

    internal static void PrintLoad(IReadOnlyList<Gift> gifts, int reindeerCount)
    {
        foreach (var g in gifts)
        {
            Console.WriteLine(g.Name + " " + Format(g.Kg) + "kg");
        }

        var total = TotalWeight(gifts);

        var verdict = IsOverloaded(total, reindeerCount) ? "OVERLOAD" : "OK " + Format(total);

        Console.WriteLine(verdict);
    }

    private static string Format(double value) =>
        value.ToString("0.0###############", CultureInfo.InvariantCulture);
}
