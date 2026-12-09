package christmastown.sleighdispatch

import scala.collection.mutable.ListBuffer

class SleighDispatcherSuite extends munit.FunSuite:

  private val calmNight: WeatherStation = _ => Forecast.Clear
  private val alwaysClear: FlightControl = (_, _) => true

  private class CountingBoard extends DepartureBoard:
    val announced = ListBuffer.empty[String]
    def announce(callSign: String, route: Route): Unit = announced += callSign

  test("dispatches a ready sleigh and announces it") {
    val board = CountingBoard()
    val dispatcher = SleighDispatcher(calmNight, alwaysClear, board)

    assert(dispatcher.dispatch(Sleigh("RUDOLPH-1", 300, 9, Route.NorthAtlantic)))

    assertEquals(board.announced.size, 1)
  }

  test("grounds an overloaded sleigh") {
    val board = CountingBoard()
    val dispatcher = SleighDispatcher(calmNight, alwaysClear, board)

    assert(!dispatcher.dispatch(Sleigh("DASHER-2", 5000, 9, Route.NorthAtlantic)))

    assert(board.announced.isEmpty)
  }

  test("grounds a sleigh in a storm") {
    val board = CountingBoard()
    val dispatcher = SleighDispatcher(_ => Forecast.Storm, alwaysClear, board)

    assert(!dispatcher.dispatch(Sleigh("COMET-3", 300, 9, Route.ArcticCircle)))

    assert(board.announced.isEmpty)
  }

  test("flies through fog") {
    val board = CountingBoard()
    val dispatcher = SleighDispatcher(_ => Forecast.Fog, alwaysClear, board)

    assert(dispatcher.dispatch(Sleigh("VIXEN-4", 300, 10, Route.SouthPacific)))

    assertEquals(board.announced.size, 1)
  }

  test("grounds a sleigh short of reindeer") {
    val board = CountingBoard()
    val dispatcher = SleighDispatcher(calmNight, alwaysClear, board)

    assert(!dispatcher.dispatch(Sleigh("CUPID-5", 300, 3, Route.NorthAtlantic)))

    assert(board.announced.isEmpty)
  }
