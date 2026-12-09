package christmastown.sleighdispatch

object SleighDispatcher:
  val MaxLoadKg = 1200
  val MinReindeer = 8

class SleighDispatcher(weather: WeatherStation, control: FlightControl, board: DepartureBoard):
  import SleighDispatcher.*

  def dispatch(sleigh: Sleigh): Boolean =
    if sleigh.loadKg > MaxLoadKg then return false

    val forecast = weather.forecastFor(sleigh.route)
    if forecast.stormy then return false

    val reindeerNeeded = if forecast.foggy then MinReindeer + 1 else MinReindeer
    if sleigh.reindeer < reindeerNeeded then return false

    val cleared = control.clear(sleigh.callSign, sleigh.route)
    if cleared then board.announce(sleigh.callSign, sleigh.route)
    cleared
