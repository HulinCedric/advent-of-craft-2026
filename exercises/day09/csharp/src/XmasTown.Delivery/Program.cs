namespace XmasTown.Delivery;

public static class Program
{
    public static void Main(string[] args)
    {
        var ledger = new DeliveryLedger(new DateOnly(2026, 12, 24));
        var planner = new DeliveryPlanner(ledger);
        planner.Verbose = true;

        planner.ChooseDeliveryMethod(new Gift("G001", "Wooden train", 1200, false), new Destination("Rovaniemi", 120, false, false));
        planner.ChooseDeliveryMethod(new Gift("G002", "Snow globe", 800, false), new Destination("Montréal", 4200, false, true));
        planner.ChooseDeliveryMethod(new Gift("G003", "Video game", 0, true), null);
        planner.ChooseDeliveryMethod(new Gift("G004", "Rocking horse", 32000, false), new Destination("Tromsø", 380, false, false));

        foreach (var line in ledger.Lines)
        {
            Console.WriteLine(line);
        }
        Console.WriteLine(string.Join(", ", ledger.CountByCode().Select(entry => entry.Key + "=" + entry.Value)));
    }
}
