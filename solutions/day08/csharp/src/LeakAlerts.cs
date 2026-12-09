namespace ChristmasTown.LeakAlerts;

/// <summary>
/// Pages the elves on night shift when the water level of a zone drops.
/// </summary>
public class LeakAlerts(IReadingStore readings, IPager pager, string pagerApiKey, TimeProvider clock)
{
    internal const int LowWaterLevel = 12;

    internal const int PagerGapMillis = 200;

    public List<Alert> AlertsFor(string zone, List<Elf> elves)
    {
        var lowest = readings.AllReadings()
            .Where(r => r.Zone == zone && r.Level < LowWaterLevel)
            .MinBy(r => r.Level);
        if (lowest is null)
        {
            return [];
        }

        return PageTheNightShift(elves, lowest.Level);
    }

    private List<Alert> PageTheNightShift(List<Elf> elves, int level)
    {
        var paged = new List<Alert>();
        foreach (var elf in elves.Where(e => e.IsOnNightShift()))
        {
            var alert = new Alert(elf.Name, level, clock.GetUtcNow());
            if (TryToPage(alert))
            {
                paged.Add(alert);
            }

            Thread.Sleep(PagerGapMillis);
        }

        return paged;
    }

    private bool TryToPage(Alert alert)
    {
        try
        {
            pager.Send(pagerApiKey, alert);
            return true;
        }
        catch (Exception)
        {
            return false;
        }
    }

    public int NightCoverage(List<Elf> elves) => elves.Count(e => e.IsOnNightShift());
}
