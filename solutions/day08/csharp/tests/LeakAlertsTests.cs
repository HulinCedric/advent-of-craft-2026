using System.Diagnostics;

namespace ChristmasTown.LeakAlerts;

public class LeakAlertsTests
{
    private static readonly DateTimeOffset Now = new(2026, 12, 1, 3, 0, 0, TimeSpan.Zero);

    private readonly List<Alert> _paged = new();
    private readonly List<long> _pagedAtTimestamps = new();

    private LeakAlerts ServiceWith(params Reading[] readings) =>
        ServiceWith(new FakeReadingStore(readings));

    private LeakAlerts ServiceWith(IReadingStore store) =>
        new(store, new RecordingPager(_paged, _pagedAtTimestamps), "test-key", new FixedTimeProvider(Now));

    private LeakAlerts ServiceWith(IPager pager, params Reading[] readings) =>
        new(new FakeReadingStore(readings), pager, "test-key", new FixedTimeProvider(Now));

    [Fact]
    public void Alerts_the_night_elf_when_the_level_is_low()
    {
        var service = ServiceWith(new Reading("north", 8));

        var alerts = service.AlertsFor("north", [new Elf("Pip", 3)]);

        Assert.Single(alerts);
        Assert.Equal("Pip", alerts[0].Elf);
        Assert.Equal(8, alerts[0].Level);
    }

    [Fact]
    public void Stays_quiet_when_the_level_is_fine()
    {
        var service = ServiceWith(new Reading("north", 20));

        Assert.Empty(service.AlertsFor("north", [new Elf("Pip", 3)]));
    }

    [Fact]
    public void Does_not_page_the_day_shift()
    {
        var service = ServiceWith(new Reading("north", 8));

        Assert.Empty(service.AlertsFor("north", [new Elf("Tilly", 1)]));
    }

    [Fact]
    public void Ignores_readings_from_other_zones()
    {
        var service = ServiceWith(new Reading("south", 8));

        Assert.Empty(service.AlertsFor("north", [new Elf("Pip", 4)]));
    }

    [Fact]
    public void Every_alert_is_paged()
    {
        var service = ServiceWith(new Reading("north", 5));

        var alerts = service.AlertsFor("north", [new Elf("Pip", 3)]);

        Assert.Equal(alerts, _paged);
    }

    [Fact]
    public void Counts_the_elves_on_shifts_three_and_four()
    {
        var service = ServiceWith();

        var coverage = service.NightCoverage([new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Tilly", 1)]);

        Assert.Equal(2, coverage);
    }

    [Fact]
    public void Pages_each_night_elf_once_for_the_zone_with_the_lowest_level()
    {
        var service = ServiceWith(new Reading("north", 9), new Reading("north", 4));

        service.AlertsFor("north", [new Elf("Pip", 3)]);

        var page = Assert.Single(_paged);
        Assert.Equal(4, page.Level);
    }

    [Fact]
    public void Reads_the_sensors_once_whatever_the_number_of_elves()
    {
        var store = new CountingReadingStore(new Reading("north", 5));
        var service = ServiceWith(store);

        service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Bo", 3)]);

        Assert.Equal(1, store.Reads);
    }

    [Fact]
    public void Stamps_the_alert_with_the_clock_time_even_when_the_pager_is_slow()
    {
        var service = ServiceWith(new SlowPager(), new Reading("north", 5));

        var alert = service.AlertsFor("north", [new Elf("Pip", 3)])[0];

        Assert.Equal(Now, alert.At);
    }

    [Fact]
    public void Keeps_paging_the_night_shift_when_one_pager_fails()
    {
        var service = ServiceWith(new PagerOfflineFor("Pip", _paged), new Reading("north", 5));

        var reported = service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4)]);

        Assert.Equal(["Wren"], _paged.Select(a => a.Elf));
        Assert.Equal(["Wren"], reported.Select(a => a.Elf));
    }

    [Fact]
    public void Leaves_a_gap_between_pages_because_the_gateway_drops_fast_messages()
    {
        var service = ServiceWith(new Reading("north", 5));

        service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4)]);

        var gap = Stopwatch.GetElapsedTime(_pagedAtTimestamps[0], _pagedAtTimestamps[1]);
        Assert.True(gap.TotalMilliseconds >= LeakAlerts.PagerGapMillis - 10, $"gap was {gap.TotalMilliseconds} ms");
    }

    private sealed class FixedTimeProvider(DateTimeOffset now) : TimeProvider
    {
        public override DateTimeOffset GetUtcNow() => now;
    }

    private sealed class FakeReadingStore(params Reading[] readings) : IReadingStore
    {
        public IReadOnlyList<Reading> AllReadings() => readings;
    }

    private sealed class CountingReadingStore(params Reading[] readings) : IReadingStore
    {
        public int Reads { get; private set; }

        public IReadOnlyList<Reading> AllReadings()
        {
            Reads++;
            return readings;
        }
    }

    private sealed class SlowPager : IPager
    {
        public void Send(string apiKey, Alert alert) => Thread.Sleep(200);
    }

    private sealed class PagerOfflineFor(string elf, List<Alert> paged) : IPager
    {
        public void Send(string apiKey, Alert alert)
        {
            if (alert.Elf == elf)
            {
                throw new InvalidOperationException("pager offline");
            }

            paged.Add(alert);
        }
    }

    private sealed class RecordingPager(List<Alert> paged, List<long> timestamps) : IPager
    {
        public void Send(string apiKey, Alert alert)
        {
            paged.Add(alert);
            timestamps.Add(Stopwatch.GetTimestamp());
        }
    }
}
