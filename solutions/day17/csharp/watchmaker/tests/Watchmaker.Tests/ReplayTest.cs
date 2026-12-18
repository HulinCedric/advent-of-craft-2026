using Town.Archive;

namespace Town;

public class ReplayTest
{
    private static string Pumps(string events, string time) =>
        Report.Parse($"2026-12-01 | PUMPS | 03:00:00 SHIFT Ivy, {events} | {time}").Replay();

    [Fact]
    public void Operator_sees_the_station_on_the_board() =>
        Assert.Equal("RED@Ivy", Pumps("03:04:00 TRIP PUMPS", "03:05:00"));

    [Fact]
    public void Morning_log_at_the_pump_house() =>
        Assert.Equal("YELLOW@Ivy", Pumps("03:01:00 WATCH PUMPS, 03:01:12 WATCH PUMPS", "03:02:00"));

    [Fact]
    public void Report_is_repeatable()
    {
        var entry = Report.Parse("2003-11-18 | MILL | 03:01:11 SHIFT Kit, 03:04:00 TRIP MILL | 03:10:00");
        Assert.Equal("RED@Kit", entry.Replay());
        Assert.Equal("RED@Kit", entry.Replay());
    }

    [Fact]
    public void Can_look_at_a_single_station() =>
        Assert.Equal("DARK", Pumps("03:04:00 TRIP MILL", "03:05:00"));

    [Fact]
    public void Events_after_the_snapshot_are_rejected() =>
        Assert.Throws<ArgumentException>(() => Pumps("03:04:00 TRIP MILL", "03:03:59"));

    [Fact]
    public void Events_cannot_go_backwards() =>
        Assert.Throws<ArgumentException>(() => Pumps("03:04:00 TRIP MILL, 03:01:00 ACK MILL", "03:05:00"));
}
