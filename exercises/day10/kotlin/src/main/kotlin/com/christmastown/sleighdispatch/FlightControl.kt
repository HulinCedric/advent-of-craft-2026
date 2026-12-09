package com.christmastown.sleighdispatch

interface FlightControl {
    fun clear(callSign: String, route: Route): Boolean
}
