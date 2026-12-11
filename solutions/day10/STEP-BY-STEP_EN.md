# Day 10: The changes nobody noticed

The dispatcher is right and the suite is green with 100% coverage. So would a test notice if a sleigh loaded to exactly
1,200 kg were grounded? No. PIT finds four changes the tests miss: `>` → `>=` on the load, `<` → `<=` on the
reindeer, the fog condition negated, and flight control's answer replaced by `true`.

The report can point us to the blind spots in our tests.

## 1. Read the baseline

The first run says **12 of 16 mutants killed**. Each survivor is a line that could be wrong without a single test
turning red.

| Survivor (PIT) | Line | What it means |
|---|---|---|
| changed conditional boundary | `loadKg() > MAX_LOAD_KG` | a sleigh at exactly 1,200 kg is never tested |
| changed conditional boundary | `reindeer() < reindeerNeeded` | exactly 8 reindeer, or 9 in fog, is never tested |
| negated conditional | `forecast.foggy()` | the fog test flies 10 reindeer, enough either way |
| replaced boolean return with true | `return cleared` | flight control always says yes |

**Why:** 100% coverage proves every line ran. The survivors show which lines nobody checked.

## 2. Put the mutant in by hand

Before you write a test, make the change yourself:

```java
if (sleigh.loadKg() >= MAX_LOAD_KG) {   // was >
```

Run the tests: green. That is the blind spot. Put the code back, write the test, then put the mutant in again:

```java
@Test
@DisplayName("a sleigh loaded exactly to the limit flies")
void at_the_limit() {
    var sleigh = new Sleigh("RUDOLPH-1", 1_200, 9, Route.NORTH_ATLANTIC);

    assertThat(dispatcher.dispatch(sleigh)).isTrue();
}
```

Red: the mutant is dead. Put the code back.

**Why:** a mutant by hand needs one run of the tests, not a whole report. The tests answer in milliseconds: that is your
feedback loop. Keep your three report runs for what you cannot guess.

Day 1: "break it on purpose to see the test notice". Here you do it to every line the report flags, and to the ones it
doesn't.

## 3. Test the edges

Each boundary survivor is a missing edge: one value on the limit, one just past it.

```java
assertThat(dispatcher.dispatch(sleigh(1_200, 8))).isTrue();   // on the load limit
assertThat(dispatcher.dispatch(sleigh(1_201, 8))).isFalse();  // one kilo over
assertThat(dispatcher.dispatch(sleigh(300, 7))).isFalse();    // one reindeer short
```

In fog, nine reindeer fly and eight stay on the ground. With eight flying on a clear night, that pair also kills the
negated fog condition.

**Why:** the starting tests use 5,000 kg and 3 reindeer. Far from the limit, `>` and `>=` say the same thing.

## 4. Make the mocks strict

The starting suite answers yes to any question, for every test:

```java
@BeforeEach
void calmNight() {
    lenient().when(weather.forecastFor(any())).thenReturn(Forecast.clear());
    lenient().when(control.clear(any(), any())).thenReturn(true);
}
```

Remove it. Each test stubs the exact question it expects, and flight control says no once:

```java
private void forecast(Forecast forecast) {
    when(weather.forecastFor(Route.NORTH_ATLANTIC)).thenReturn(forecast);
}

private void flightControlAnswers(boolean cleared) {
    when(control.clear("RUDOLPH-1", Route.NORTH_ATLANTIC)).thenReturn(cleared);
}

@Test
@DisplayName("grounds a sleigh that flight control does not clear, without announcing it")
void grounds_a_sleigh_flight_control_refuses() {
    forecast(Forecast.clear());
    flightControlAnswers(false);

    assertThat(dispatcher.dispatch(sleigh(300, 8))).isFalse();

    verify(board, never()).announce(any(), any());
}
```

With strict stubs (Mockito's default), a call with other arguments fails the test.

**Why:** a mock that answers any question agrees with any code. `return cleared` → `return true` survived because
flight control never said no.

- ⚠️ Warning: `verifyNoMoreInteractions` everywhere also kills mutants, but it ties the tests to every call the code
  makes. Use it where the absence of a call is the behaviour.
- Variation: hand-written fakes (a weather station backed by a map) kill the same mutants and read well.

## 5. Look beyond the report

The final run says 16 of 16. Now try what the report never does.

**Pass the wrong argument.** Ask the weather for a fixed route, or announce the wrong call sign. With `any()`, nothing
notices. Exact stubs catch the call sign; one route is not enough to catch a fixed route:

```java
@ParameterizedTest
@EnumSource(Route.class)
@DisplayName("dispatches a ready sleigh and announces it on its own route")
void dispatches_a_ready_sleigh(Route route) {
    when(weather.forecastFor(route)).thenReturn(Forecast.clear());
    when(control.clear("COMET-3", route)).thenReturn(true);

    assertThat(dispatcher.dispatch(new Sleigh("COMET-3", 300, 8, route))).isTrue();

    verify(board).announce("COMET-3", route);
}
```

**Delete a whole rule.** Remove the storm check. Does the storm test go red? Once the calm night is gone, flight
control is not stubbed in that test, so it answers `false` by default and grounds the sleigh anyway:

```java
void storm() {
    forecast(Forecast.storm());

    assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();   // still passes without the storm check
}
```

The test passes for the wrong reason, and the score still says 100%. Check that nobody else was asked:

```java
void storm() {
    forecast(Forecast.storm());

    assertThat(dispatcher.dispatch(sleigh(300, 9))).isFalse();

    verifyNoInteractions(control, board);                         // red as soon as the storm check is gone
}
```

Day 8: a test must fail "for the right reason". A grounding test that passes because flight control said no by default
isn't checking its rule.

- Variation: make flight control answer `true` in every grounding test, so only the rule under test can ground the
  sleigh.

**Change the limit.** `MAX_LOAD_KG = 1_100`: with its default mutators, PIT never changes a constant, but the edge tests
of step 3 already catch it.

**Why:** a mutation score can go up while a test starts passing for the wrong reason.

## The final code

You should end up with:

```java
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
```

The dispatcher itself does not change.

[Java](../../solutions/day10/java/) · [C#](../../solutions/day10/csharp/) · [Kotlin](../../solutions/day10/kotlin/) · [TypeScript](../../solutions/day10/typescript/) ·
[Python](../../solutions/day10/python/) · [Rust](../../solutions/day10/rust/) · [Scala](../../solutions/day10/scala/)

## Share your experience

- Which survivor surprised you the most?
- When did you play your joker, and would you play it at the same moment again?
- How did it feel to find a change the report never tried?

## What doing it by hand revealed

- A mutant you put in yourself shows the blind spot with one run of the tests, without spending a report run.
- The report flags lines; you find the questions it never asks: a wrong argument, a deleted rule, a changed limit.

## What to remember

1. **Test coverage is not everything:** it proves a line ran, not that it was checked.
2. **A boundary survivor is a missing edge:** test on the limit and one step past it.
3. **Mutating the code by hand is cheap,** and rerunning the tests against it shows their blind spots.
4. **Strict mocks: a mock that answers any question agrees with any code.** Stub the exact arguments, and make the
   collaborator say no at least once.
