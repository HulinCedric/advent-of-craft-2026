namespace ChristmasTown.Scheduling;

public class ReindeerSchedulerServiceTests
{
    private readonly RecordingListener _events = new();

    private ReindeerSchedulerService Service()
    {
        var publisher = new SchedulingEventPublisher();
        publisher.RegisterListener(_events);
        return new ReindeerSchedulerService(new DefaultSleighPositionAssigner(), publisher);
    }

    private static IReindeer Reindeer(string name, double speed) =>
        ReindeerBuilder.AReindeer().WithIdentifier("R-" + name).WithName(name).WithSpeedRating(speed).Build();

    private static IReindeer Rudolph(double speed) =>
        ReindeerBuilder.AReindeer().WithIdentifier("R-Rudolph").WithName("Rudolph")
            .WithSpeedRating(speed).AsLeadReindeer().Build();

    private static IReindeer Unfit(string name, double speed) =>
        ReindeerBuilder.AReindeer().WithIdentifier("R-" + name).WithName(name)
            .WithSpeedRating(speed).UnfitForDuty().Build();

    private static List<string> Names(SchedulingResult result) => result.Formation.Select(r => r.Name).ToList();

    [Fact]
    public void ShouldPlaceRudolphInLeadEvenWhenHeIsNotTheFastest()
    {
        var result = Service().ScheduleTeam([Reindeer("Comet", 44.1), Rudolph(30.0)]);
        Assert.Equal("Rudolph", Names(result)[0]);
    }

    [Fact]
    public void ShouldPlaceTheOthersFastestFirst()
    {
        var result = Service().ScheduleTeam(
            [Reindeer("Vixen", 39.8), Rudolph(55.0), Reindeer("Comet", 44.1), Reindeer("Dasher", 42.5)]);
        Assert.Equal(["Rudolph", "Comet", "Dasher", "Vixen"], Names(result));
    }

    [Fact]
    public void ShouldLeaveUnfitReindeerOutOfTheFormation()
    {
        var result = Service().ScheduleTeam([Rudolph(55.0), Unfit("Comet", 44.1), Reindeer("Dasher", 42.5)]);
        Assert.Equal(["Rudolph", "Dasher"], Names(result));
    }

    [Fact]
    public void ShouldRefuseATeamOfOne()
    {
        var result = Service().ScheduleTeam([Rudolph(55.0)]);
        Assert.False(result.IsSuccess);
    }

    [Fact]
    public void ShouldRefuseATeamOfTen()
    {
        var team = new List<IReindeer>(ReindeerFactory.CreateStandardTeam()) { Reindeer("Olive", 38.0) };
        Assert.False(Service().ScheduleTeam(team).IsSuccess);
    }

    [Fact]
    public void ShouldRefuseATeamWithFewerThanTwoFitReindeer()
    {
        var result = Service().ScheduleTeam([Rudolph(55.0), Unfit("Comet", 44.1)]);
        Assert.False(result.IsSuccess);
    }

    [Fact]
    public void ShouldScheduleStandardTeamSuccessfully()
    {
        Assert.True(Service().ScheduleStandardTeam().IsSuccess);
    }

    [Fact]
    public void ShouldScheduleStandardTeamOfNine()
    {
        Assert.Equal(9, Service().ScheduleStandardTeam().Formation.Count);
    }

    [Fact]
    public void ShouldReturnErrorMessageWhenTeamIsTooSmall()
    {
        var result = Service().ScheduleTeam([Rudolph(55.0)]);
        Assert.Equal("Team size must be between 2 and 9, got: 1", result.ErrorMessage);
    }

    [Fact]
    public void ShouldPublishSuccessEventWhenSchedulingSucceeds()
    {
        Service().ScheduleStandardTeam();
        Assert.Equal(SchedulingEventType.Success, _events.Events[0].Type);
    }

    [Fact]
    public void ShouldPublishFailedEventWhenSchedulingFails()
    {
        Service().ScheduleTeam([Rudolph(55.0)]);
        Assert.Equal(SchedulingEventType.Failed, _events.Events[0].Type);
    }

    [Fact]
    public void ShouldReturnFailureForNullTeam()
    {
        Assert.False(Service().ScheduleTeam(null).IsSuccess);
    }

    [Fact]
    public void ShouldRejectNullPositionAssigner()
    {
        Assert.Throws<ArgumentException>(() => new ReindeerSchedulerService(null, new SchedulingEventPublisher()));
    }

    private sealed class RecordingListener : ISchedulingEventListener
    {
        public List<SchedulingEvent> Events { get; } = new();

        public void OnEvent(SchedulingEvent schedulingEvent) => Events.Add(schedulingEvent);
    }
}
