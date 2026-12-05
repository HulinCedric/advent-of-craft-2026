using WaterNetwork;
using Xunit;

namespace WaterNetwork.Tests;

public sealed class StationHealthServiceTests
{
    [Fact]
    public void Builds_a_health_report_for_every_station()
    {
        var scenario = ScenarioFactory.Create(3);
        var repository = new FakeStationRepository(scenario.Stations, scenario.Measurements);

        var report = new StationHealthService(repository).GetHealthReport();

        Assert.Equal(3, report.Count);
        Assert.All(report, health => Assert.Equal(4.2, health.Pressure));
    }

    [Fact]
    public void Keeps_station_names_and_order_when_only_some_have_measurements()
    {
        var dry = new Station(Guid.NewGuid(), "Dry station");
        var pumping = new Station(Guid.NewGuid(), "Pumping station");
        var recordedAt = new DateTimeOffset(2026, 12, 24, 8, 0, 0, TimeSpan.Zero);
        var repository = new FakeStationRepository(
            [dry, pumping],
            new Dictionary<Guid, Measurement> { [pumping.Id] = new(pumping.Id, 4.2, recordedAt) });

        var report = new StationHealthService(repository).GetHealthReport();

        Assert.Equal(
            new[] { new StationHealth(dry.Name, 0, null), new StationHealth(pumping.Name, 4.2, recordedAt) },
            report);
    }

    [Fact]
    public void Keeps_a_zero_pressure_when_a_measurement_is_missing()
    {
        var station = new Station(Guid.NewGuid(), "Dry station");
        var repository = new FakeStationRepository(
            [station],
            new Dictionary<Guid, Measurement>());

        var health = Assert.Single(new StationHealthService(repository).GetHealthReport());

        Assert.Equal(0, health.Pressure);
        Assert.Null(health.RecordedAt);
    }
}

