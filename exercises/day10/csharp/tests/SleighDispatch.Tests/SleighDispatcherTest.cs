using NSubstitute;

namespace ChristmasTown.SleighDispatch.Tests;

public class SleighDispatcherTest
{
    private readonly IWeatherStation _weather = Substitute.For<IWeatherStation>();
    private readonly IFlightControl _control = Substitute.For<IFlightControl>();
    private readonly IDepartureBoard _board = Substitute.For<IDepartureBoard>();
    private readonly SleighDispatcher _dispatcher;

    public SleighDispatcherTest()
    {
        _weather.ForecastFor(Arg.Any<Route>()).Returns(Forecast.Clear());
        _control.Clear(Arg.Any<string>(), Arg.Any<Route>()).Returns(true);
        _dispatcher = new SleighDispatcher(_weather, _control, _board);
    }

    [Fact]
    public void Dispatches_a_ready_sleigh_and_announces_it()
    {
        var sleigh = new Sleigh("RUDOLPH-1", 1200, 8, Route.NorthAtlantic);

        Assert.True(_dispatcher.Dispatch(sleigh));

        _weather.Received(1).ForecastFor(Route.NorthAtlantic);
        _control.Received(1).Clear("RUDOLPH-1", Route.NorthAtlantic);
        _board.Received(1).Announce("RUDOLPH-1", Route.NorthAtlantic);
    }

    [Fact]
    public void Grounds_an_overloaded_sleigh()
    {
        var sleigh = new Sleigh("DASHER-2", 1_201, 9, Route.NorthAtlantic);

        Assert.False(_dispatcher.Dispatch(sleigh));

        _weather.DidNotReceive().ForecastFor(Arg.Any<Route>());
        _control.DidNotReceive().Clear(Arg.Any<string>(), Arg.Any<Route>());
        _board.DidNotReceive().Announce(Arg.Any<string>(), Arg.Any<Route>());
    }

    [Fact]
    public void Grounds_a_sleigh_in_a_storm()
    {
        _weather.ForecastFor(Arg.Any<Route>()).Returns(Forecast.Storm());
        var sleigh = new Sleigh("COMET-3", 300, 9, Route.ArcticCircle);

        Assert.False(_dispatcher.Dispatch(sleigh));

        _control.DidNotReceive().Clear(Arg.Any<string>(), Arg.Any<Route>());
        _board.DidNotReceive().Announce(Arg.Any<string>(), Arg.Any<Route>());
    }

    [Fact]
    public void Flies_through_fog()
    {
        _weather.ForecastFor(Arg.Any<Route>()).Returns(Forecast.Fog());
        var sleigh = new Sleigh("VIXEN-4", 300, 9, Route.SouthPacific);

        Assert.True(_dispatcher.Dispatch(sleigh));

        _weather.Received().ForecastFor(Route.SouthPacific);
        _control.Received().Clear("VIXEN-4", Route.SouthPacific);
        _board.Received().Announce("VIXEN-4", Route.SouthPacific);
    }
    
    [Fact]
    public void Grounds_a_sleigh_short_of_reindeer_in_fog()
    {
        _weather.ForecastFor(Arg.Any<Route>()).Returns(Forecast.Fog());
        var sleigh = new Sleigh("VIXEN-4", 300, 8, Route.SouthPacific);

        Assert.False(_dispatcher.Dispatch(sleigh));
       
        _control.DidNotReceive().Clear(Arg.Any<string>(), Arg.Any<Route>());
        _board.DidNotReceive().Announce(Arg.Any<string>(), Arg.Any<Route>());
    }

    [Fact]
    public void Grounds_a_sleigh_short_of_reindeer()
    {
        var sleigh = new Sleigh("CUPID-5", 300, 3, Route.NorthAtlantic);

        Assert.False(_dispatcher.Dispatch(sleigh));

        _control.DidNotReceive().Clear(Arg.Any<string>(), Arg.Any<Route>());
        _board.DidNotReceive().Announce(Arg.Any<string>(), Arg.Any<Route>());
    }
    
    [Fact]
    public void Grounds_a_sleigh_when_flight_control_denies_clearance()
    {
        _control.Clear(Arg.Any<string>(), Arg.Any<Route>()).Returns(false);
        var sleigh = new Sleigh("RUDOLPH-1", 1200, 8, Route.NorthAtlantic);

        Assert.False(_dispatcher.Dispatch(sleigh));

        _board.DidNotReceive().Announce(Arg.Any<string>(), Arg.Any<Route>());
    }
}
