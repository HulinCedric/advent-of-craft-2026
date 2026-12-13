namespace ChristmasTown.Scheduling;

public class AbsoluteSpeedCalculatorTests
{

    [Fact]
    public void ShouldReturnSameInstanceEveryTime()
    {
        Assert.Same(AbsoluteSpeedCalculator.Instance, AbsoluteSpeedCalculator.Instance);
    }

    [Fact]
    public void ShouldReturnSpeedRatingAsEffectiveSpeed()
    {
        var dasher = new Reindeer("R-001", "Dasher", 42.5, false, true);
        Assert.Equal(42.5, AbsoluteSpeedCalculator.Instance.CalculateEffectiveSpeed(dasher));
    }

    [Fact]
    public void ShouldSortFastestFirstWithComparer()
    {
        var vixen = new Reindeer("R-001", "Vixen", 39.8, false, true);
        var comet = new Reindeer("R-002", "Comet", 44.1, false, true);
        var reindeer = new List<IReindeer> { vixen, comet };

        reindeer.Sort(((ISpeedCalculator)AbsoluteSpeedCalculator.Instance).ToComparer());

        Assert.Equal(new IReindeer[] { comet, vixen }, reindeer);
    }
}
