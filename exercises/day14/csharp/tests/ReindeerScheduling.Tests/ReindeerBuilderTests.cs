namespace ChristmasTown.Scheduling;

public class ReindeerBuilderTests
{
    [Fact]
    public void ShouldBuildReindeerWithIdentifier()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Dasher").WithSpeedRating(42.5).Build();
        Assert.Equal("R-001", reindeer.Identifier);
    }

    [Fact]
    public void ShouldBuildReindeerWithName()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Dasher").WithSpeedRating(42.5).Build();
        Assert.Equal("Dasher", reindeer.Name);
    }

    [Fact]
    public void ShouldBuildReindeerWithSpeedRating()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Dasher").WithSpeedRating(42.5).Build();
        Assert.Equal(42.5, reindeer.SpeedRating);
    }

    [Fact]
    public void ShouldNotBeLeadReindeerByDefault()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Dasher").WithSpeedRating(42.5).Build();
        Assert.False(reindeer.IsLeadReindeer);
    }

    [Fact]
    public void ShouldMarkAsLeadReindeer()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Rudolph").WithSpeedRating(55.0).AsLeadReindeer().Build();
        Assert.True(reindeer.IsLeadReindeer);
    }

    [Fact]
    public void ShouldMarkAsUnfitForDuty()
    {
        var reindeer = ReindeerBuilder.AReindeer()
            .WithIdentifier("R-001").WithName("Dasher").WithSpeedRating(42.5).UnfitForDuty().Build();
        Assert.False(reindeer.IsFitForDuty);
    }

    [Fact]
    public void ShouldReturnSameBuilderForChaining()
    {
        var builder = ReindeerBuilder.AReindeer();
        Assert.Same(builder, builder.WithName("Dasher"));
    }

    [Fact]
    public void ShouldWrapValidationErrorWhenNameIsMissing()
    {
        var builder = ReindeerBuilder.AReindeer().WithIdentifier("R-001").WithSpeedRating(42.5);
        Assert.Throws<ReindeerSchedulingException>(() => builder.Build());
    }
}
