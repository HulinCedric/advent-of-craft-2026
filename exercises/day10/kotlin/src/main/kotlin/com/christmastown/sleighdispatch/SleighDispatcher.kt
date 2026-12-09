package com.christmastown.sleighdispatch

class SleighDispatcher(
    private val weather: WeatherStation,
    private val control: FlightControl,
    private val board: DepartureBoard,
) {
    fun dispatch(sleigh: Sleigh): Boolean {
        if (sleigh.loadKg > MAX_LOAD_KG) {
            return false
        }

        val forecast = weather.forecastFor(sleigh.route)
        if (forecast.stormy) {
            return false
        }

        val reindeerNeeded = if (forecast.foggy) MIN_REINDEER + 1 else MIN_REINDEER
        if (sleigh.reindeer < reindeerNeeded) {
            return false
        }

        val cleared = control.clear(sleigh.callSign, sleigh.route)
        if (cleared) {
            board.announce(sleigh.callSign, sleigh.route)
        }
        return cleared
    }

    companion object {
        const val MAX_LOAD_KG = 1_200
        const val MIN_REINDEER = 8
    }
}
