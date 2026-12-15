namespace ChristmasTown.Scheduling;

public class ReindeerSchedulerTests
{
    private static Reindeer Fit(string name, double speed) => new(name, speed, true);

    private static Reindeer Unfit(string name, double speed) => new(name, speed, false);

    private static List<string> Names(IReadOnlyList<Reindeer> team) =>
        ReindeerScheduler.Formation(team).Select(r => r.Name).ToList();

    [Fact]
    public void RudolphLeadsEvenWhenHeIsNotTheFastest()
    {
        Assert.Equal("Rudolph", Names([Fit("Comet", 44.1), Fit("Rudolph", 30.0)])[0]);
    }

    [Fact]
    public void TheOthersFlyFastestFirst()
    {
        Assert.Equal(["Rudolph", "Comet", "Dasher", "Vixen"],
            Names([Fit("Vixen", 39.8), Fit("Rudolph", 55.0), Fit("Comet", 44.1), Fit("Dasher", 42.5)]));
    }

    [Fact]
    public void UnfitReindeerStayInTheStable()
    {
        Assert.Equal(["Rudolph", "Dasher"], Names([Fit("Rudolph", 55.0), Unfit("Comet", 44.1), Fit("Dasher", 42.5)]));
    }

    [Fact]
    public void ATeamOfOneIsRefused()
    {
        var refusal = Assert.Throws<ArgumentException>(() => ReindeerScheduler.Formation([Fit("Rudolph", 55.0)]));
        Assert.Equal("Team size must be 2-9, got: 1", refusal.Message);
    }

    [Fact]
    public void ATeamOfTenIsRefused()
    {
        var team = new List<Reindeer>(ReindeerScheduler.StandardTeam) { Fit("Olive", 38.0) };
        var refusal = Assert.Throws<ArgumentException>(() => ReindeerScheduler.Formation(team));
        Assert.Equal("Team size must be 2-9, got: 10", refusal.Message);
    }

    [Fact]
    public void ATeamNeedsTwoFitReindeer()
    {
        var refusal = Assert.Throws<ArgumentException>(
            () => ReindeerScheduler.Formation([Fit("Rudolph", 55.0), Unfit("Comet", 44.1)]));
        Assert.Equal("Not enough fit reindeer for duty, got: 1", refusal.Message);
    }
}
