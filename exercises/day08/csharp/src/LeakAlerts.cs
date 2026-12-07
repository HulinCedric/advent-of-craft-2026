namespace ChristmasTown.LeakAlerts;

/// <summary>
/// Pages the elves on night shift when the water level of a zone drops.
/// </summary>
public class LeakAlerts
{
    private const string PagerApiKey = "sk-xmas-7f3a9c";

    private readonly IReadingStore _readings;
    private readonly IPager _pager;

    public LeakAlerts(IReadingStore readings, IPager pager)
    {
        _readings = readings;
        _pager = pager;
    }

    public List<Alert> AlertsFor(string zone, List<Elf> elves)
    {
        var result = new List<Alert>();
        try // a pager hiccup must never take the night shift down
        {
            foreach (var elf in elves)
            {
                if (!IsNightShift(elf))
                {
                    continue;
                }

                foreach (var r in _readings.AllReadings())
                {
                    if (r.Zone == zone && r.Level < 12)
                    {
                        var alert = new Alert(elf.Name, r.Level, DateTimeOffset.UtcNow);
                        result.Add(alert);
                        _pager.Send(PagerApiKey, alert);
                        Thread.Sleep(200); // pager gateway drops messages faster than 5/s
                    }
                }
            }
        }
        catch (Exception)
        {
            // already logged by the gateway
        }

        return result;
    }

    public int NightCoverage(List<Elf> elves)
    {
        var count = 0;
        foreach (var elf in elves)
        {
            if (OnNight(elf))
            {
                count++;
            }
        }

        return count;
    }

    internal bool IsNightShift(Elf elf)
    {
        return elf.Shift == 3 || elf.Shift == 4;
    }

    internal bool OnNight(Elf elf)
    {
        return elf.Shift == 3 || elf.Shift == 4;
    }
}
