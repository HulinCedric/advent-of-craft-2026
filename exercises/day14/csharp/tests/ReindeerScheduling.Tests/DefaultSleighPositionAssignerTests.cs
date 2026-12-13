namespace ChristmasTown.Scheduling;

public class DefaultSleighPositionAssignerTests
{
    private readonly DefaultSleighPositionAssigner _assigner = new();

    private static IReindeer Reindeer(string name, double speed) =>
        new Reindeer("R-" + name, name, speed, false, true);

    private static IReindeer Rudolph(double speed) =>
        new Reindeer("R-Rudolph", "Rudolph", speed, true, true);

    private static IReindeer Unfit(string name, double speed) =>
        new Reindeer("R-" + name, name, speed, false, false);

    private static List<string> Names(IReadOnlyList<IReindeer> formation) => formation.Select(r => r.Name).ToList();

    [Fact]
    public void ShouldAssignRudolphToPositionZero()
    {
        var formation = _assigner.AssignPositions([Reindeer("Comet", 44.1), Rudolph(30.0)]);
        Assert.Equal("Rudolph", formation[0].Name);
    }

    [Fact]
    public void ShouldAssignFastestReindeerFirst()
    {
        var formation = _assigner.AssignPositions(
            [Reindeer("Vixen", 39.8), Rudolph(55.0), Reindeer("Comet", 44.1), Reindeer("Dasher", 42.5)]);
        Assert.Equal(["Rudolph", "Comet", "Dasher", "Vixen"], Names(formation));
    }

    [Fact]
    public void ShouldFilterOutUnfitReindeer()
    {
        var formation = _assigner.AssignPositions([Rudolph(55.0), Unfit("Comet", 44.1), Reindeer("Dasher", 42.5)]);
        Assert.Equal(["Rudolph", "Dasher"], Names(formation));
    }

    [Fact]
    public void ShouldThrowSleighCapacityExceptionForTeamOfOne()
    {
        Assert.Throws<SleighCapacityException>(() => _assigner.AssignPositions([Rudolph(55.0)]));
    }

    [Fact]
    public void ShouldThrowSleighCapacityExceptionForNullList()
    {
        Assert.Throws<SleighCapacityException>(() => _assigner.AssignPositions(null));
    }

    [Fact]
    public void ShouldThrowSleighCapacityExceptionWhenNotEnoughFitReindeer()
    {
        Assert.Throws<SleighCapacityException>(() => _assigner.AssignPositions([Rudolph(55.0), Unfit("Comet", 44.1)]));
    }

    [Fact]
    public void ShouldReturnReadOnlyFormation()
    {
        var formation = _assigner.AssignPositions([Rudolph(55.0), Reindeer("Comet", 44.1)]);
        Assert.Throws<NotSupportedException>(() => ((IList<IReindeer>)formation).Add(Reindeer("Dasher", 42.5)));
    }

    [Fact]
    public void ShouldUseInjectedSpeedCalculator()
    {
        var slowestFirst = new DefaultSleighPositionAssigner(new SlowestFirstCalculator());
        var formation = slowestFirst.AssignPositions([Rudolph(55.0), Reindeer("Comet", 44.1), Reindeer("Vixen", 39.8)]);
        Assert.Equal(["Rudolph", "Vixen", "Comet"], Names(formation));
    }

    [Fact]
    public void ShouldRejectNullSpeedCalculator()
    {
        Assert.Throws<ArgumentException>(() => new DefaultSleighPositionAssigner(null));
    }

    private sealed class SlowestFirstCalculator : ISpeedCalculator
    {
        public double CalculateEffectiveSpeed(IReindeer reindeer) => -reindeer.SpeedRating;
    }
}
