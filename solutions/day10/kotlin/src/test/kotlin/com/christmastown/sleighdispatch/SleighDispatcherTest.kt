package com.christmastown.sleighdispatch

import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@DisplayName("Sleigh dispatcher")
class SleighDispatcherTest {
    private val weather = mockk<WeatherStation>()
    private val control = mockk<FlightControl>()
    private val board = mockk<DepartureBoard>()
    private val dispatcher = SleighDispatcher(weather, control, board)

    private fun sleigh(loadKg: Int, reindeer: Int) = Sleigh("RUDOLPH-1", loadKg, reindeer, Route.NORTH_ATLANTIC)

    private fun forecast(forecast: Forecast) {
        every { weather.forecastFor(Route.NORTH_ATLANTIC) } returns forecast
    }

    private fun flightControlAnswers(cleared: Boolean) {
        every { control.clear("RUDOLPH-1", Route.NORTH_ATLANTIC) } returns cleared
        justRun { board.announce("RUDOLPH-1", Route.NORTH_ATLANTIC) }
    }

    @ParameterizedTest
    @EnumSource(Route::class)
    fun `dispatches a ready sleigh and announces it on its own route`(route: Route) {
        every { weather.forecastFor(route) } returns Forecast.clear()
        every { control.clear("COMET-3", route) } returns true
        justRun { board.announce("COMET-3", route) }

        assertTrue(dispatcher.dispatch(Sleigh("COMET-3", 300, 8, route)))

        verify(exactly = 1) { board.announce("COMET-3", route) }
    }

    @Test
    fun `grounds a sleigh that flight control does not clear, without announcing it`() {
        forecast(Forecast.clear())
        flightControlAnswers(false)

        assertFalse(dispatcher.dispatch(sleigh(300, 8)))

        verify(exactly = 0) { board.announce(any(), any()) }
    }

    @Nested
    inner class Load {
        @Test
        fun `a sleigh loaded exactly to the limit flies`() {
            forecast(Forecast.clear())
            flightControlAnswers(true)

            assertTrue(dispatcher.dispatch(sleigh(1_200, 8)))
        }

        @Test
        fun `one kilo over the limit grounds the sleigh before asking anyone`() {
            assertFalse(dispatcher.dispatch(sleigh(1_201, 8)))

            confirmVerified(weather, control, board)
        }
    }

    @Nested
    inner class Weather {
        @Test
        fun `a storm on the route grounds the sleigh`() {
            forecast(Forecast.storm())

            assertFalse(dispatcher.dispatch(sleigh(300, 9)))

            verify(exactly = 0) { control.clear(any(), any()) }
        }

        @Test
        fun `in fog, nine reindeer fly`() {
            forecast(Forecast.fog())
            flightControlAnswers(true)

            assertTrue(dispatcher.dispatch(sleigh(300, 9)))
        }

        @Test
        fun `in fog, eight reindeer stay on the ground`() {
            forecast(Forecast.fog())

            assertFalse(dispatcher.dispatch(sleigh(300, 8)))

            verify(exactly = 0) { control.clear(any(), any()) }
        }
    }

    @Nested
    inner class Reindeer {
        @Test
        fun `seven reindeer stay on the ground`() {
            forecast(Forecast.clear())

            assertFalse(dispatcher.dispatch(sleigh(300, 7)))

            verify(exactly = 0) { control.clear(any(), any()) }
        }
    }
}
