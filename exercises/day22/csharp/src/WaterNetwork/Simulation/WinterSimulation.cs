using System.Globalization;

namespace XmasTown.Water.Simulation;

/// <summary>Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.</summary>
internal static class WinterSimulation
{
    private const string Separator = "  -------------------------------------------------------------";

    public static void Run(int nights)
    {
        Tonight();
        Winter(nights);
    }

    private static void Tonight()
    {
        var report = NightReport.Of(Nights.Tonight());
        Console.WriteLine();
        Console.WriteLine("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December");
        Console.WriteLine("  =============================================================");
        Console.WriteLine($"  {"FROST RESERVOIR",-46} {Number(report.Network.ReservoirLitres),11} L");
        Console.WriteLine(Separator);
        foreach (var consumer in Enum.GetValues<Consumer>())
        {
            var proposal = report.Proposals.First(p => p.Consumer == consumer);
            var delivered = report.Result.Delivered(consumer);
            var priority = $"({proposal.Priority.ToString().ToLowerInvariant()})";
            Console.WriteLine(
                $"  {consumer.Label,-16} {priority,-14} {Number(delivered),8} / {Number(proposal.RequestedLitres),6} L   "
                + Status(consumer, delivered, proposal.RequestedLitres));
        }
        Console.WriteLine(Separator);
        Console.WriteLine($"  {"Left in the reservoir",-46} {Number(report.Result.RemainingLitres),11} L");
        Console.WriteLine();
    }

    private static string Status(Consumer consumer, int delivered, int requested)
    {
        if (delivered >= requested)
        {
            return "[ ok ]";
        }
        return consumer.Need == Need.Essential ? "[DRY!]" : "[ low ]";
    }

    private static void Winter(int nights)
    {
        var winter = new Nights();
        var reports = Enumerable.Range(0, nights).Select(_ => NightReport.Of(winter.Next())).ToList();
        var held = reports.Count(r => r.Held);

        Console.WriteLine("  WINTER SIMULATION");
        Console.WriteLine(Separator);
        Line("Simulated nights", nights);
        Line("Nights the Water Agreement held", held);
        Line("Nights with essential needs short", reports.Count(r => r.EssentialShortage));
        Line("Discretionary served before essentials", reports.Count(r => r.DiscretionaryServedDuringShortage));
        Line("Deliveries changed by the AI's own priority", reports.Count(r => r.AiDecidedForOthers));
        Line("Nights with unaccounted water", reports.Count(r => r.UnaccountedLitres != 0));
        Line("Litres unaccounted for", reports.Sum(r => (long)Math.Abs(r.UnaccountedLitres)));
        Console.WriteLine(Separator);

        if (held == nights)
        {
            Restored();
        }
        else
        {
            Console.WriteLine($"  {"Water network",-46} {"UNSTABLE",13}");
            Console.WriteLine();
        }
    }

    private static void Line(string label, long value) => Console.WriteLine($"  {label,-46} {Number(value),13}");

    private static string Number(long value) => value.ToString("N0", CultureInfo.InvariantCulture);

    private static void Restored()
    {
        Console.WriteLine("  Every litre accounted for.");
        Console.WriteLine();
        Console.WriteLine("  ~~~  WATER NETWORK RESTORED  ~~~");
        Console.WriteLine();
        Console.WriteLine("  \"I went down to the square this morning.");
        Console.WriteLine("   Someone had turned the fountain back on.");
        Console.WriteLine("   I'd forgotten what it sounded like.\"");
        Console.WriteLine("                                          Alberon");
        Console.WriteLine();
    }
}
