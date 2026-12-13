namespace ChristmasTown.Scheduling;

public class ReindeerTests
{
    [Fact]
    public void ShouldReturnIdentifier()
    {
        var reindeer = new Reindeer("R-001", "Dasher", 42.5, false, true);
        Assert.Equal("R-001", reindeer.Identifier);
    }

    [Fact]
    public void ShouldReturnName()
    {
        var reindeer = new Reindeer("R-001", "Dasher", 42.5, false, true);
        Assert.Equal("Dasher", reindeer.Name);
    }

    [Fact]
    public void ShouldReturnSpeedRating()
    {
        var reindeer = new Reindeer("R-001", "Dasher", 42.5, false, true);
        Assert.Equal(42.5, reindeer.SpeedRating);
    }

    [Fact]
    public void ShouldReturnLeadReindeerFlag()
    {
        var reindeer = new Reindeer("R-001", "Rudolph", 55.0, true, true);
        Assert.True(reindeer.IsLeadReindeer);
    }

    [Fact]
    public void ShouldRejectBlankName()
    {
        Assert.Throws<ArgumentException>(() => new Reindeer("R-001", "  ", 42.5, false, true));
    }

    [Fact]
    public void ShouldRejectZeroSpeed()
    {
        Assert.Throws<ArgumentException>(() => new Reindeer("R-001", "Dasher", 0, false, true));
    }

    [Fact]
    public void ShouldBeEqualWhenIdentifiersAreEqual()
    {
        var first = new Reindeer("R-001", "Dasher", 42.5, false, true);
        var second = new Reindeer("R-001", "Dancer", 41.0, false, true);
        Assert.Equal(first, second);
    }

    [Fact]
    public void ShouldNotBeEqualWhenIdentifiersDiffer()
    {
        var first = new Reindeer("R-001", "Dasher", 42.5, false, true);
        var second = new Reindeer("R-002", "Dasher", 42.5, false, true);
        Assert.NotEqual(first, second);
    }

    [Fact]
    public void ShouldFormatToString()
    {
        var reindeer = new Reindeer("R-001", "Dasher", 42.5, false, true);
        Assert.StartsWith("Reindeer[id=R-001, name=Dasher", reindeer.ToString());
    }
}
