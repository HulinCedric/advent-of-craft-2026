using System.Runtime.CompilerServices;
using System.Text;

namespace XmasTown.Delivery.Tests;

public class DeliveryNightTests
{
    private static readonly int[] Weights = { 0, 600, 999, 1000, 1200, 30000, 30001 };
    private static readonly int[] Distances = { 120, 499, 500, 501, 4200 };
    private static readonly (bool Sea, bool Ocean)[] Waters = { (false, false), (true, false), (false, true), (true, true) };

    [Fact]
    public void Pins_the_deliveries_of_the_night()
    {
        var ledger = new DeliveryLedger(new DateOnly(2026, 12, 24));
        var planner = new DeliveryPlanner(ledger);
        var report = new StringBuilder();
        var number = 0;

        foreach (var digital in new[] { false, true })
        {
            foreach (var weight in Weights)
            {
                foreach (var destination in Destinations())
                {
                    var gift = new Gift("G" + (++number).ToString("D3"), "Gift", weight, digital);
                    var before = ledger.Lines.Count;
                    planner.ChooseDeliveryMethod(gift, destination);
                    var codes = ledger.Lines.Skip(before).Select(line => line.Split(';')[2]);
                    report.Append(gift.Id).Append(" digital=").Append(digital).Append(" weight=").Append(weight)
                        .Append(" -> ").Append(Describe(destination))
                        .Append(" : ").Append(string.Join(",", codes)).Append('\n');
                }
            }
        }
        report.Append(string.Join(", ", ledger.CountByCode().Select(entry => entry.Key + "=" + entry.Value))).Append('\n');

        Verify(report.ToString());
    }

    private static IEnumerable<Destination?> Destinations()
    {
        yield return null;
        foreach (var distance in Distances)
        {
            foreach (var water in Waters)
            {
                yield return new Destination("City", distance, water.Sea, water.Ocean);
            }
        }
    }

    private static string Describe(Destination? destination)
    {
        if (destination == null)
        {
            return "nowhere";
        }
        return destination.DistanceKm + "km sea=" + destination.CrossesSea + " ocean=" + destination.CrossesOcean;
    }

    private static void Verify(string received, [CallerFilePath] string testFile = "")
    {
        var folder = Path.GetDirectoryName(testFile)!;
        var approvedFile = Path.Combine(folder, "DeliveryNightTests.approved.txt");
        var receivedFile = Path.Combine(folder, "DeliveryNightTests.received.txt");
        var approved = File.Exists(approvedFile) ? File.ReadAllText(approvedFile) : "";
        if (approved != received)
        {
            File.WriteAllText(receivedFile, received);
            Assert.Fail("The night changed: compare " + receivedFile + " with " + approvedFile);
        }
        File.Delete(receivedFile);
    }
}
