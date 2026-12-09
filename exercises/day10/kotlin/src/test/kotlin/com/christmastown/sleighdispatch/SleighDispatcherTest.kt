package com.christmastown.sleighdispatch

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@DisplayName("Sleigh dispatcher")
class SleighDispatcherTest {
    private val weather = mockk<WeatherStation>()
    private val control = mockk<FlightControl>(relaxed = true)
    private val board = mockk<DepartureBoard>(relaxed = true)
    private val dispatcher = SleighDispatcher(weather, control, board)

    @BeforeEach
    fun calmNight() {
        every { weather.forecastFor(any()) } returns Forecast.clear()
        every { control.clear(any(), any()) } returns true
    }

    @Test
    fun `dispatches a ready sleigh and announces it`() {
        val sleigh = Sleigh("RUDOLPH-1", 300, 9, Route.NORTH_ATLANTIC)

        assertTrue(dispatcher.dispatch(sleigh))

        verify { weather.forecastFor(any()) }
        verify { control.clear(any(), any()) }
        verify { board.announce(any(), any()) }
    }

    @Test
    fun `grounds an overloaded sleigh`() {
        val sleigh = Sleigh("DASHER-2", 5_000, 9, Route.NORTH_ATLANTIC)

        assertFalse(dispatcher.dispatch(sleigh))

        verify(exactly = 0) { board.announce(any(), any()) }
    }

    @Test
    fun `grounds a sleigh in a storm`() {
        every { weather.forecastFor(any()) } returns Forecast.storm()
        val sleigh = Sleigh("COMET-3", 300, 9, Route.ARCTIC_CIRCLE)

        assertFalse(dispatcher.dispatch(sleigh))

        verify(exactly = 0) { board.announce(any(), any()) }
    }

    @Test
    fun `flies through fog`() {
        every { weather.forecastFor(any()) } returns Forecast.fog()
        val sleigh = Sleigh("VIXEN-4", 300, 10, Route.SOUTH_PACIFIC)

        assertTrue(dispatcher.dispatch(sleigh))

        verify { board.announce(any(), any()) }
    }

    @Test
    fun `grounds a sleigh short of reindeer`() {
        val sleigh = Sleigh("CUPID-5", 300, 3, Route.NORTH_ATLANTIC)

        assertFalse(dispatcher.dispatch(sleigh))

        verify(exactly = 0) { board.announce(any(), any()) }
    }
}
