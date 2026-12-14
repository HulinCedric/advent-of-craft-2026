using static ChristmasTown.SleighTeam.Tests.Clock;

namespace ChristmasTown.SleighTeam.Tests;

public class ReindeerFitnessTests
{
    private readonly ReindeerFitness _fitness = new(AtNow());

    [Fact]
    public void Healthy_reindeer_can_fly() =>
        Assert.True(_fitness.CanFly(new Reindeer("Dasher", true, [])));

    [Fact]
    public void Sick_reindeer_cannot_fly() =>
        Assert.False(_fitness.CanFly(new Reindeer("Comet", false, [])));

    [Fact]
    public void A_reindeer_that_flew_exactly_8_hours_can_fly() =>
        Assert.True(_fitness.CanFly(DasherFlying(new Flight(Now.AddHours(-10), Now.AddHours(-2)))));

    [Fact]
    public void A_reindeer_that_flew_more_than_8_hours_must_rest() =>
        Assert.False(_fitness.CanFly(DasherFlying(new Flight(Now.AddHours(-11), Now.AddHours(-2)))));

    [Fact]
    public void Minutes_add_up_across_flights()
    {
        var longTour = new Flight(Now.AddHours(-12), Now.AddHours(-12).AddMinutes(470));
        var shortHop = new Flight(Now.AddHours(-2), Now.AddHours(-2).AddMinutes(50));

        Assert.False(_fitness.CanFly(DasherFlying(longTour, shortHop)));
    }

    [Fact]
    public void Only_the_part_of_a_flight_inside_the_last_24_hours_counts()
    {
        var lateLastNight = new Flight(Now.AddHours(-26), Now.AddHours(-23));
        var thisMorning = new Flight(Now.AddHours(-10), Now.AddHours(-10).AddMinutes(450));

        Assert.False(_fitness.CanFly(DasherFlying(lateLastNight, thisMorning)));
    }

    [Fact]
    public void A_flight_that_ended_more_than_24_hours_ago_does_not_count() =>
        Assert.True(_fitness.CanFly(DasherFlying(new Flight(Now.AddHours(-40), Now.AddHours(-30)))));

    private static Reindeer DasherFlying(params Flight[] flights) => new("Dasher", true, flights);
}
