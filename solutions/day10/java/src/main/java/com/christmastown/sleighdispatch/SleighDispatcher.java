package com.christmastown.sleighdispatch;

public class SleighDispatcher {
    static final int MAX_LOAD_KG = 1_200;
    static final int MIN_REINDEER = 8;

    private final WeatherStation weather;
    private final FlightControl control;
    private final DepartureBoard board;

    public SleighDispatcher(WeatherStation weather, FlightControl control, DepartureBoard board) {
        this.weather = weather;
        this.control = control;
        this.board = board;
    }

    public boolean dispatch(Sleigh sleigh) {
        if (sleigh.loadKg() > MAX_LOAD_KG) {
            return false;
        }

        Forecast forecast = weather.forecastFor(sleigh.route());
        if (forecast.stormy()) {
            return false;
        }

        int reindeerNeeded = forecast.foggy() ? MIN_REINDEER + 1 : MIN_REINDEER;
        if (sleigh.reindeer() < reindeerNeeded) {
            return false;
        }

        boolean cleared = control.clear(sleigh.callSign(), sleigh.route());
        if (cleared) {
            board.announce(sleigh.callSign(), sleigh.route());
        }
        return cleared;
    }
}
