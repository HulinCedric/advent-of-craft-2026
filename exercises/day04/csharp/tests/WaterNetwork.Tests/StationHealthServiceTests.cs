using WaterNetwork;
using Xunit;

namespace WaterNetwork.Tests;

public sealed class StationHealthServiceTests
{
    [Fact]
    public void Builds_a_health_report_for_every_station()
    {
        var scenario = ScenarioFactory.Create(3);
        var repository = new FakeStationRepository(
            scenario.Stations,
            scenario.Measurements);

        var report = new StationHealthService(repository).GetHealthReport();

        Assert.Equal(3, report.Count);
        Assert.All(report, health => Assert.Equal(4.2, health.Pressure));
    }

    [Fact]
    public void Keeps_a_zero_pressure_when_a_measurement_is_missing()
    {
        var station = new Station(Guid.NewGuid(), "Dry station");
        var repository = new FakeStationRepository(
            [station],
            new Dictionary<Guid, Measurement>());

        var report = new StationHealthService(repository).GetHealthReport();

        var health = Assert.Single(report);
        Assert.Equal(0, health.Pressure);
        Assert.Null(health.RecordedAt);
    }
}

