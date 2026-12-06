using System.Globalization;

namespace ChristmasTown.LoadingBay;

public static class SleighLoad
{
    internal static void PrintLoad(IReadOnlyList<Gift> gifts)
    {
        double total = 0;
        foreach (var g in gifts)
        {
            total += g.Kg;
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

    private static string Format(double value) =>
        value.ToString("0.0###############", CultureInfo.InvariantCulture);
}
