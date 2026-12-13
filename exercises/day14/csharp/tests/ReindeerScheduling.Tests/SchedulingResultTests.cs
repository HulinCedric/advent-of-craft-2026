namespace ChristmasTown.Scheduling;

public class SchedulingResultTests
{
    private readonly IReindeer _dasher = new Reindeer("R-001", "Dasher", 42.5, false, true);

    [Fact]
    public void ShouldBeSuccessfulWhenCreatedWithSuccess()
    {
        Assert.True(SchedulingResult.Success([_dasher]).IsSuccess);
    }

    [Fact]
    public void ShouldNotBeSuccessfulWhenCreatedWithFailure()
    {
        Assert.False(SchedulingResult.Failure("boom").IsSuccess);
    }

    [Fact]
    public void ShouldReturnErrorMessageWhenFailed()
    {
        Assert.Equal("boom", SchedulingResult.Failure("boom").ErrorMessage);
    }

    [Fact]
    public void ShouldReturnFormationOrThrowWhenSuccessful()
    {
        Assert.Equal([_dasher], SchedulingResult.Success([_dasher]).GetFormationOrThrow());
    }

    [Fact]
    public void ShouldThrowFromGetFormationOrThrowWhenFailed()
    {
        var result = SchedulingResult.Failure("boom");
        Assert.Throws<ReindeerSchedulingException>(() => result.GetFormationOrThrow());
    }

    [Fact]
    public void ShouldFormatSuccessToString()
    {
        Assert.Equal("SchedulingResult[SUCCESS, formation=1 reindeer]", SchedulingResult.Success([_dasher]).ToString());
    }
}
