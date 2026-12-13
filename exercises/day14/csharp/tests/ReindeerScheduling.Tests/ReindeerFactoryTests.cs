namespace ChristmasTown.Scheduling;

public class ReindeerFactoryTests
{

    [Fact]
    public void ShouldCreateStandardTeamOfNine()
    {
        Assert.Equal(9, ReindeerFactory.CreateStandardTeam().Count);
    }

    [Fact]
    public void ShouldCreateStandardTeamWithRudolph()
    {
        var team = ReindeerFactory.CreateStandardTeam();
        Assert.Contains(team, r => r.Name == "Rudolph");
    }

    [Fact]
    public void ShouldCreateReadOnlyStandardTeam()
    {
        var team = ReindeerFactory.CreateStandardTeam();
        Assert.Throws<NotSupportedException>(() => ((IList<IReindeer>)team).Add(team[0]));
    }
}
