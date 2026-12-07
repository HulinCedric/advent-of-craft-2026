using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoadPrinter
{
    internal static void PrintLoad(IReadOnlyList<Gift> gifts)
    {
        foreach (var g in gifts)
        {
            Console.WriteLine(g.Name + " " + Format(g.Kg) + "kg");
        }

        var total = TotalKg(gifts);
        if (IsOverload(total))
            Console.WriteLine("OVERLOAD");
        else
            Console.WriteLine("OK " + Format(total));
    }

    private static bool IsOverload(double total) => total > 500;

    private static double TotalKg(IReadOnlyList<Gift> gifts) => gifts.Sum(g => g.Kg);

    private static string Format(double value) => value.ToString("0.0###############", CultureInfo.InvariantCulture);
}