package christmastown.sleighdispatch

import scala.collection.mutable.ListBuffer

class SleighDispatcherSuite extends munit.FunSuite:

  private class RecordingBoard extends DepartureBoard:
    val announced = ListBuffer.empty[(String, Route)]
    def announce(callSign: String, route: Route): Unit = announced += ((callSign, route))

  private def weather(forecasts: (Route, Forecast)*): WeatherStation = forecasts.toMap.apply(_)

  private def control(answers: ((String, Route), Boolean)*): FlightControl =
    val known = answers.toMap
    (callSign, route) => known((callSign, route))

  private val nobodyAsked: (WeatherStation, FlightControl) =
    (_ => fail("the weather station was asked"), (_, _) => fail("flight control was asked"))

  private def sleigh(loadKg: Int, reindeer: Int) = Sleigh("RUDOLPH-1", loadKg, reindeer, Route.NorthAtlantic)

  private def night(forecast: Forecast, cleared: Boolean, board: DepartureBoard) =
    SleighDispatcher(
      weather(Route.NorthAtlantic -> forecast),
      control(("RUDOLPH-1", Route.NorthAtlantic) -> cleared),
      board
    )

  Route.values.foreach { route =>
    test(s"dispatches a ready sleigh and announces it on its own route ($route)") {
      val board = RecordingBoard()
      val dispatcher = SleighDispatcher(weather(route -> Forecast.Clear), control(("COMET-3", route) -> true), board)

      assert(dispatcher.dispatch(Sleigh("COMET-3", 300, 8, route)))

      assertEquals(board.announced.toList, List(("COMET-3", route)))
    }
  }

  test("grounds a sleigh that flight control does not clear, without announcing it") {
    val board = RecordingBoard()

    assert(!night(Forecast.Clear, cleared = false, board).dispatch(sleigh(300, 8)))

    assert(board.announced.isEmpty)
  }

  test("load: a sleigh loaded exactly to the limit flies") {
    assert(night(Forecast.Clear, cleared = true, RecordingBoard()).dispatch(sleigh(1200, 8)))
  }

  test("load: one kilo over the limit grounds the sleigh before asking anyone") {
    val (weather, control) = nobodyAsked
    val board = RecordingBoard()

    assert(!SleighDispatcher(weather, control, board).dispatch(sleigh(1201, 8)))

    assert(board.announced.isEmpty)
  }

  test("weather: a storm on the route grounds the sleigh") {
    val board = RecordingBoard()

    assert(!night(Forecast.Storm, cleared = true, board).dispatch(sleigh(300, 9)))

    assert(board.announced.isEmpty)
  }

  test("weather: in fog, nine reindeer fly") {
    assert(night(Forecast.Fog, cleared = true, RecordingBoard()).dispatch(sleigh(300, 9)))
  }

  test("weather: in fog, eight reindeer stay on the ground") {
    val board = RecordingBoard()

    assert(!night(Forecast.Fog, cleared = true, board).dispatch(sleigh(300, 8)))

    assert(board.announced.isEmpty)
  }

  test("reindeer: seven reindeer stay on the ground") {
    val board = RecordingBoard()

    assert(!night(Forecast.Clear, cleared = true, board).dispatch(sleigh(300, 7)))

    assert(board.announced.isEmpty)
  }
