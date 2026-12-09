package com.christmastown.sleighdispatch;

public record Forecast(boolean stormy, boolean foggy) {

    public static Forecast clear() {
        return new Forecast(false, false);
    }

    public static Forecast storm() {
        return new Forecast(true, false);
    }

    public static Forecast fog() {
        return new Forecast(false, true);
    }
}
