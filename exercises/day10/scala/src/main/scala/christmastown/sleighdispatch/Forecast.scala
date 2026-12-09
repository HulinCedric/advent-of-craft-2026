package christmastown.sleighdispatch

final case class Forecast(stormy: Boolean, foggy: Boolean)

object Forecast:
  val Clear: Forecast = Forecast(stormy = false, foggy = false)
  val Storm: Forecast = Forecast(stormy = true, foggy = false)
  val Fog: Forecast = Forecast(stormy = false, foggy = true)
