using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoad
{
    internal static void PrintLoad(IReadOnlyList<Gift> gifts)
    {
        var total = TotalKg(gifts);
        foreach (var g in gifts)
        {
            Console.WriteLine(g.Name + " " + Format(g.Kg) + "kg");
        }
        if (total > 500)
        {
            Console.WriteLine("OVERLOAD");
        }
        else
        {
            Console.WriteLine("OK " + Format(total));
        }
    }

    private static double TotalKg(IReadOnlyList<Gift> gifts)
    {
        double total = gifts.Sum(g => g.Kg);
        return total;
    }

    private static string Format(double value) =>
        value.ToString("0.0###############", CultureInfo.InvariantCulture);
}
