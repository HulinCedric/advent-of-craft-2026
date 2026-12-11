package christmastown.sleighdispatch

trait WeatherStation:
  def forecastFor(route: Route): Forecast

trait FlightControl:
  def clear(callSign: String, route: Route): Boolean

trait DepartureBoard:
  def announce(callSign: String, route: Route): Unit
