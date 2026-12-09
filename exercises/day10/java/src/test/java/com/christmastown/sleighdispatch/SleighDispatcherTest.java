package com.christmastown.sleighdispatch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("Sleigh dispatcher")
class SleighDispatcherTest {

    @Mock
    WeatherStation weather;
    @Mock
    FlightControl control;
    @Mock
    DepartureBoard board;
    @InjectMocks
    SleighDispatcher dispatcher;

    @BeforeEach
    void calmNight() {
        lenient().when(weather.forecastFor(any())).thenReturn(Forecast.clear());
        lenient().when(control.clear(any(), any())).thenReturn(true);
    }

    @Test
    @DisplayName("dispatches a ready sleigh and announces it")
    void dispatches_a_ready_sleigh() {
        var sleigh = new Sleigh("RUDOLPH-1", 300, 9, Route.NORTH_ATLANTIC);

        assertThat(dispatcher.dispatch(sleigh)).isTrue();

        verify(weather).forecastFor(any());
        verify(control).clear(any(), any());
        verify(board).announce(any(), any());
    }

    @Test
    @DisplayName("grounds an overloaded sleigh")
    void grounds_an_overloaded_sleigh() {
        var sleigh = new Sleigh("DASHER-2", 5_000, 9, Route.NORTH_ATLANTIC);

        assertThat(dispatcher.dispatch(sleigh)).isFalse();

        verify(board, never()).announce(any(), any());
    }

    @Test
    @DisplayName("grounds a sleigh in a storm")
    void grounds_a_sleigh_in_a_storm() {
        when(weather.forecastFor(any())).thenReturn(Forecast.storm());
        var sleigh = new Sleigh("COMET-3", 300, 9, Route.ARCTIC_CIRCLE);

        assertThat(dispatcher.dispatch(sleigh)).isFalse();

        verify(board, never()).announce(any(), any());
    }

    @Test
    @DisplayName("flies through fog")
    void flies_through_fog() {
        when(weather.forecastFor(any())).thenReturn(Forecast.fog());
        var sleigh = new Sleigh("VIXEN-4", 300, 10, Route.SOUTH_PACIFIC);

        assertThat(dispatcher.dispatch(sleigh)).isTrue();

        verify(board).announce(any(), any());
    }

    @Test
    @DisplayName("grounds a sleigh short of reindeer")
    void grounds_a_sleigh_short_of_reindeer() {
        var sleigh = new Sleigh("CUPID-5", 300, 3, Route.NORTH_ATLANTIC);

        assertThat(dispatcher.dispatch(sleigh)).isFalse();

        verify(board, never()).announce(any(), any());
    }
}
