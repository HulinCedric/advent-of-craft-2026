package com.christmastown.sleighdispatch;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    private static Sleigh sleigh(int loadKg, int reindeer) {
        return new Sleigh("RUDOLPH-1", loadKg, reindeer, Route.NORTH_ATLANTIC);
    }

    private void forecast(Forecast forecast) {
        when(weather.forecastFor(Route.NORTH_ATLANTIC)).thenReturn(forecast);
    }

    private void flightControlAnswers(boolean cleared) {
        when(control.clear("RUDOLPH-1", Route.NORTH_ATLANTIC)).thenReturn(cleared);
    }

    @ParameterizedTest
    @EnumSource(Route.class)
    @DisplayName("dispatches a ready sleigh and announces it on its own route")
    void dispatches_a_ready_sleigh(Route route) {
        when(weather.forecastFor(route)).thenReturn(Forecast.clear());
        when(control.clear("COMET-3", route)).thenReturn(true);

        assertThat(dispatcher.dispatch(new Sleigh("COMET-3", 300, 8, route))).isTrue();

        verify(board).announce("COMET-3", route);
    }

    @Test
    @DisplayName("grounds a sleigh that flight control does not clear, without announcing it")
    void grounds_a_sleigh_flight_control_refuses() {
        forecast(Forecast.clear());
        flightControlAnswers(false);

        assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

        verify(board, never()).announce(any(), any());
    }

    @Nested
    @DisplayName("load")
    class Load {

        @Test
        @DisplayName("a sleigh loaded exactly to the limit flies")
        void at_the_limit() {
            forecast(Forecast.clear());
            flightControlAnswers(true);

            assertThat(dispatcher.dispatch(sleigh(1_200, 8))).isTrue();
        }

        @Test
        @DisplayName("one kilo over the limit grounds the sleigh before asking anyone")
        void one_kilo_over() {
            assertThat(dispatcher.dispatch(sleigh(1_201, 8))).isFalse();

            verifyNoInteractions(weather, control, board);
        }
    }

    @Nested
    @DisplayName("weather")
    class Weather {

        @Test
        @DisplayName("a storm on the route grounds the sleigh")
        void storm() {
            forecast(Forecast.storm());

            assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();

            verifyNoInteractions(control, board);
        }

        @Test
        @DisplayName("in fog, nine reindeer fly")
        void fog_with_nine() {
            forecast(Forecast.fog());
            flightControlAnswers(true);

            assertThat(dispatcher.dispatch(sleigh(300, 9))).isTrue();
        }

        @Test
        @DisplayName("in fog, eight reindeer stay on the ground")
        void fog_with_eight() {
            forecast(Forecast.fog());

            assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

            verifyNoInteractions(control, board);
        }
    }

    @Nested
    @DisplayName("reindeer")
    class Reindeer {

        @Test
        @DisplayName("seven reindeer stay on the ground")
        void seven() {
            forecast(Forecast.clear());

            assertThat(dispatcher.dispatch(sleigh(300, 7))).isFalse();

            verifyNoInteractions(control, board);
        }
    }
}
