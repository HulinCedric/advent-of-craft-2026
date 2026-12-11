package com.christmastown.sleighdispatch

data class Forecast(val stormy: Boolean, val foggy: Boolean) {
    companion object {
        fun clear() = Forecast(stormy = false, foggy = false)

        fun storm() = Forecast(stormy = true, foggy = false)

        fun fog() = Forecast(stormy = false, foggy = true)
    }
}
