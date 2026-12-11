package com.christmastown.sleighdispatch

interface WeatherStation {
    fun forecastFor(route: Route): Forecast
}
