namespace ChristmasTown.LeakAlerts;

public class LeakAlertsTests
{
    private readonly List<Alert> _paged = new();
    private readonly FakeReadingStore _readingStore = new();
    private readonly RecordingPager _pager;

    public LeakAlertsTests() => _pager = new RecordingPager(_paged);

    private LeakAlerts ServiceWith(params Reading[] readings)
    {
        _readingStore.AlreadyContains(readings);

        return new LeakAlerts(_readingStore, _pager);
    }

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
    public void Pages_the_night_elf_only_once_for_the_same_drop()
    {
        var service = ServiceWith(
            new Reading("north", 8),
            new Reading("north", 8));

        service.AlertsFor("north", [new Elf("Pip", 3)]);

        Assert.Single(_paged);
    }

    [Fact]
    public void Pages_each_night_elf_only_once_for_the_same_drop()
    {
        var service = ServiceWith(
            new Reading("north", 8),
            new Reading("north", 8));

        service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4)]);

        Assert.Equal(["Pip", "Wren"], _paged.Select(alert => alert.Elf));
    }

    [Fact]
    public void Pages_the_rest_of_the_night_shift_when_a_pager_fails()
    {
        _pager.WillFailFor("Pip");
        var service = ServiceWith(new Reading("north", 8));

        service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4)]);

        Assert.Equal(["Wren"], _paged.Select(alert => alert.Elf).ToList());
    }

    [Fact]
    public void Stays_quiet_when_the_level_is_fine()
    {
        var service = ServiceWith(new Reading("north", 20));

        Assert.Empty(service.AlertsFor("north", [new Elf("Pip", 3)]));
    }

    [Fact]
    public void Does_not_load_the_store_more_as_the_night_shift_grows()
    {
        var service = ServiceWith(new Reading("north", 20));

        service.AlertsFor("north", [new Elf("Pip", 3), new Elf("Wren", 4)]);

        _readingStore.ShouldHaveBeenCalledOnce();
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
    public void Stamps_the_alert_with_the_current_time()
    {
        var service = ServiceWith(new Reading("north", 5));

        var alert = service.AlertsFor("north", [new Elf("Pip", 3)])[0];

        Assert.InRange((DateTimeOffset.UtcNow - alert.At).Duration().TotalMilliseconds, 0, 350);
    }

    [Fact]
    public void Stamps_the_alert_with_the_current_time_even_when_the_pager_is_slow()
    {
        _pager.WillRespondAfter(TimeSpan.FromMilliseconds(200));
        var service = ServiceWith(new Reading("north", 5));

        var alert = service.AlertsFor("north", [new Elf("Pip", 3)])[0];

        Assert.InRange((DateTimeOffset.UtcNow - alert.At).Duration().TotalMilliseconds, 0, 350);
    }

    private sealed class FakeReadingStore : IReadingStore
    {
        private int _calls;
        private IReadOnlyList<Reading> _readings = [];

        public IReadOnlyList<Reading> AllReadings()
        {
            _calls++;
            return _readings;
        }

        public void AlreadyContains(params Reading[] readings) => _readings = readings;

        public void ShouldHaveBeenCalledOnce() => Assert.Equal(1, _calls);
    }

    private sealed class RecordingPager(List<Alert> paged) : IPager
    {
        private TimeSpan _responseTime = TimeSpan.Zero;
        private string? _elfWithAFailingPager;

        public void WillRespondAfter(TimeSpan responseTime) => _responseTime = responseTime;

        public void WillFailFor(string elf) => _elfWithAFailingPager = elf;

        public void Send(string apiKey, Alert alert)
        {
            Thread.Sleep(_responseTime);
            if (alert.Elf == _elfWithAFailingPager)
            {
                throw new InvalidOperationException($"The pager of {alert.Elf} is down");
            }

            paged.Add(alert);
        }
    }
}
