using NSubstitute;

namespace ChristmasTown.SleighDispatch.Tests;

public class SleighDispatcherTest
{
    private const string CallSign = "RUDOLPH-1";

    private readonly IWeatherStation _weather = Substitute.For<IWeatherStation>();
    private readonly IFlightControl _control = Substitute.For<IFlightControl>();
    private readonly IDepartureBoard _board = Substitute.For<IDepartureBoard>();
    private readonly SleighDispatcher _dispatcher;

    public SleighDispatcherTest() => _dispatcher = new SleighDispatcher(_weather, _control, _board);

    private static Sleigh Sleigh(int loadKg, int reindeer) => new(CallSign, loadKg, reindeer, Route.NorthAtlantic);

    private void ForecastIs(Forecast forecast) => _weather.ForecastFor(Route.NorthAtlantic).Returns(forecast);

    private void FlightControlAnswers(bool cleared) => _control.Clear(CallSign, Route.NorthAtlantic).Returns(cleared);

    public static TheoryData<Route> Routes => new(Enum.GetValues<Route>());

    [Theory]
    [MemberData(nameof(Routes))]
    public void Dispatches_a_ready_sleigh_and_announces_it_on_its_own_route(Route route)
    {
        _weather.ForecastFor(route).Returns(Forecast.Clear());
        _control.Clear("COMET-3", route).Returns(true);

        Assert.True(_dispatcher.Dispatch(new Sleigh("COMET-3", 300, 8, route)));

        _board.Received(1).Announce("COMET-3", route);
    }

    [Fact]
    public void Grounds_a_sleigh_flight_control_refuses_without_announcing_it()
    {
        ForecastIs(Forecast.Clear());
        FlightControlAnswers(false);

        Assert.False(_dispatcher.Dispatch(Sleigh(300, 8)));

        _board.DidNotReceiveWithAnyArgs().Announce(default!, default);
    }

    [Fact]
    public void A_sleigh_loaded_exactly_to_the_limit_flies()
    {
        ForecastIs(Forecast.Clear());
        FlightControlAnswers(true);

        Assert.True(_dispatcher.Dispatch(Sleigh(1_200, 8)));
    }

    [Fact]
    public void One_kilo_over_the_limit_grounds_the_sleigh_before_asking_anyone()
    {
        Assert.False(_dispatcher.Dispatch(Sleigh(1_201, 8)));

        Assert.Empty(_weather.ReceivedCalls());
        Assert.Empty(_control.ReceivedCalls());
        Assert.Empty(_board.ReceivedCalls());
    }

    [Fact]
    public void A_storm_on_the_route_grounds_the_sleigh()
    {
        ForecastIs(Forecast.Storm());
        FlightControlAnswers(true);

        Assert.False(_dispatcher.Dispatch(Sleigh(300, 9)));

        Assert.Empty(_board.ReceivedCalls());
    }

    [Fact]
    public void In_fog_nine_reindeer_fly()
    {
        ForecastIs(Forecast.Fog());
        FlightControlAnswers(true);

        Assert.True(_dispatcher.Dispatch(Sleigh(300, 9)));
    }

    [Fact]
    public void In_fog_eight_reindeer_stay_on_the_ground()
    {
        ForecastIs(Forecast.Fog());
        FlightControlAnswers(true);

        Assert.False(_dispatcher.Dispatch(Sleigh(300, 8)));

        Assert.Empty(_board.ReceivedCalls());
    }

    [Fact]
    public void Seven_reindeer_stay_on_the_ground()
    {
        ForecastIs(Forecast.Clear());
        FlightControlAnswers(true);

        Assert.False(_dispatcher.Dispatch(Sleigh(300, 7)));

        Assert.Empty(_board.ReceivedCalls());
    }
}
