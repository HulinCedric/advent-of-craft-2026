# Day 08: No red test, no bounty

Four reports, every test green. This day is not about fixing bugs, it is about proving them: a bounty is paid for a
test that fails on today's code, for the reason you name. Then you fix. The examples below are in Java; you were asked
to fix one bug, and this walkthrough fixes all four so you can compare.

## Before anything: your bounty board

Keep one row per report: the cause you suspect, and the test that proves it.

| Bounty | Suspect | Red test | Red today? |
|---|---|---|---|
| 1, Pip | one page per low reading | two low readings, one elf: expects 1 page | yes: 2 pages |

**A test you never saw red claims nothing.** A test written after the fix may be green for any reason.

## 1. Pip's six pages

The service loops on the readings inside the loop on the elves, and pages for each low reading of the zone. Several
readings of the same drop, several pages.

```java
    @Test
    void pagesEachNightElfOnceForTheZoneWithTheLowestLevel() {
        LeakAlerts service = serviceWith(new Reading("north", 9), new Reading("north", 4));

        service.alertsFor("north", List.of(new Elf("Pip", 3)));

        assertThat(paged).hasSize(1);
        assertThat(paged.get(0).level()).isEqualTo(4);
    }
```

On the starting code it fails with two pages. That is the reason the report names: the same drop, read twice.

```java
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
```

One page per night elf, carrying the lowest level of the zone.

*Why:* the report is one instant. Ask how the same effect can happen again: more readings, more elves, the same elf
twice.

> ⚠️ Red is not enough: read *why* it is red. A roster with Pip three times and one reading also goes red, and a
> `distinct()` makes it green. The bug Pip reported is still there: two low readings still page him twice.

## 2. The sensor database that chokes

`allReadings()` is called inside the loop on the elves: one full read per night elf. Count the reads.

```java
    @Test
    void readsTheSensorsOnceWhateverTheNumberOfElves() {
        AtomicInteger reads = new AtomicInteger();
        LeakAlerts service = new LeakAlerts(() -> {
            reads.incrementAndGet();
            return List.of(new Reading("north", 5));
        }, pager, "test-key", Clock.fixed(NOW, ZoneOffset.UTC));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4), new Elf("Bo", 3)));

        assertThat(reads).hasValue(1);
    }
```

Three reads on the starting code. The fix is already in step 1: the store is read once, before the loop.

*Why:* "worse when the roster is big" is a hint about the edge case. Your test needs more than one elf to show it.

## 3. The build that fails one night in three

The time test compares the alert with the wall clock, with a 350 ms margin. The alert is stamped *before* the send
and the 200 ms pause:

```java
        assertThat(alert.at()).isCloseTo(Instant.now(), within(350, ChronoUnit.MILLIS));
```

A slow machine is enough to cross the line. Don't wait for it: create it. Give the original test a pager that takes
200 ms, and it fails on every run. The flake is now reproduced on demand.

Then inject a clock and assert the exact instant:

```java
    @Test
    void stampsTheAlertWithTheClockTimeEvenWhenThePagerIsSlow() {
        Pager slowPager = (apiKey, alert) -> sleep(200);
        LeakAlerts service = serviceWith(slowPager, new Reading("north", 5));

        Alert alert = service.alertsFor("north", List.of(new Elf("Pip", 3))).get(0);

        assertThat(alert.at()).isEqualTo(NOW);
    }
```

```java
            Alert alert = new Alert(elf.name(), level, clock.instant());
```

*Why:* a test that fails sometimes is waiting for a condition. A slow collaborator is one more edge case of your
system.

> ⚠️ Widening the margin, retrying the test or disabling it hides the flake. Deleting the pause makes it pass and
> breaks the pager (step 5).

> Variation: a slow reading store reproduces it too, as long as the test fails on every run for that reason.

## 4. Wren's night

Nobody can reproduce it, because every test has one elf and a pager that never fails. Look at what surrounds the loop:

```java
        try { // a pager hiccup must never take the night shift down
            ...
        } catch (RuntimeException e) {
            // already logged by the gateway
        }
```

Both comments lie. When Pip's pager fails, the exception ends the loop and nobody after him is paged. Pip is before
Wren on the roster. Model that failing collaborator:

```java
    @Test
    void keepsPagingTheNightShiftWhenOnePagerFails() {
        Pager pipsPagerIsAtTheRepairShop = (apiKey, alert) -> {
            if (alert.elf().equals("Pip")) {
                throw new IllegalStateException("pager offline");
            }
            paged.add(alert);
        };
        LeakAlerts service = serviceWith(pipsPagerIsAtTheRepairShop, new Reading("north", 5));

        List<Alert> reported = service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        assertThat(paged).extracting(Alert::elf).containsExactly("Wren");
        assertThat(reported).extracting(Alert::elf).containsExactly("Wren");
    }
```

On the starting code Wren is never paged, and the report still lists Pip: the alert was added before the send. Page
each elf on their own, and report only what went out:

```java
            if (tryToPage(alert)) {
                paged.add(alert);
            }
```

```java
    private boolean tryToPage(Alert alert) {
        try {
            pager.send(pagerApiKey, alert);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
```

*Why:* the symptom names Wren, the cause is Pip's pager. Ask what happens when a collaborator says no, in a test,
before production asks it for you.

> ⚠️ Removing the catch-all is not the fix: the whole run crashes and Wren is still not paged. The test expects Wren
> paged, not an exception.

> ⚠️ Wren paged but Pip still in the report: half the bounty.

## 5. The pause that looks guilty

```java
                    Thread.sleep(200); // pager gateway drops messages faster than 5/s
```

A speed test on `alertsFor` goes red. It proves the service is slow, not that it is wrong: the gateway drops messages
faster than five a second. Keep the pause, and pin it so that nobody "optimizes" it away:

```java
    @Test
    void leavesAGapBetweenPagesBecauseTheGatewayDropsFastMessages() {
        LeakAlerts service = serviceWith(new Reading("north", 5));

        service.alertsFor("north", List.of(new Elf("Pip", 3), new Elf("Wren", 4)));

        long gapMillis = (pagedAtNanos.get(1) - pagedAtNanos.get(0)) / 1_000_000;
        assertThat(gapMillis).isGreaterThanOrEqualTo(LeakAlerts.PAGER_GAP_MILLIS - 10);
    }
```

*Why:* a red test is evidence, not a verdict. You still judge what it proves.

## 6. What no test can prove red

Some risks fail no test today. Write them on the board as questions, not as fixes:

- the pager key is in the source: it moves out, and it must be **rotated**, it is in the git history;
- the night-shift rule was written twice (`isNightShift`, `onNight`): identical today. It now lives in one place,
  `Elf.isOnNightShift()`;
- `12`: in which unit, and why? Ask before you name it. The solution calls it `LOW_WATER_LEVEL`, which promises no unit.

## 7. Isolate the loop

All four bounties are paid and the tests are green: now you can refactor. `alertsFor` does two things, finding the
lowest reading and paging the night shift. Give the loop its own name:

```java
    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
        if (lowest.isEmpty()) {
            return List.of();
        }
        return pageTheNightShift(elves, lowest.get().level());
    }

    private List<Alert> pageTheNightShift(List<Elf> elves, int level) {
        List<Alert> paged = new ArrayList<>();
        for (Elf elf : elves) {
            if (!elf.isOnNightShift()) {
                continue;
            }
            Alert alert = new Alert(elf.name(), level, clock.instant());
            if (tryToPage(alert)) {
                paged.add(alert);
            }
            waitForPager();
        }
        return paged;
    }
```

*Why:* each method answers one question. The loop no longer sits under a condition, and the method that pages
the shift says so.

## The final code

You should end up with:

```java
package com.christmastown.leakalerts;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Pages the elves on night shift when the water level of a zone drops.
 */
public class LeakAlerts {

    static final int LOW_WATER_LEVEL = 12;
    static final long PAGER_GAP_MILLIS = 200;

    private final ReadingStore readings;
    private final Pager pager;
    private final String pagerApiKey;
    private final Clock clock;

    public LeakAlerts(ReadingStore readings, Pager pager, String pagerApiKey, Clock clock) {
        this.readings = readings;
        this.pager = pager;
        this.pagerApiKey = pagerApiKey;
        this.clock = clock;
    }

    public List<Alert> alertsFor(String zone, List<Elf> elves) {
        Optional<Reading> lowest = readings.allReadings().stream()
                .filter(r -> r.zone().equals(zone) && r.level() < LOW_WATER_LEVEL)
                .min(Comparator.comparingInt(Reading::level));
        if (lowest.isEmpty()) {
            return List.of();
        }
        return pageTheNightShift(elves, lowest.get().level());
    }

    private List<Alert> pageTheNightShift(List<Elf> elves, int level) {
        List<Alert> paged = new ArrayList<>();
        for (Elf elf : elves) {
            if (!elf.isOnNightShift()) {
                continue;
            }
            Alert alert = new Alert(elf.name(), level, clock.instant());
            if (tryToPage(alert)) {
                paged.add(alert);
            }
            waitForPager();
        }
        return paged;
    }

    private boolean tryToPage(Alert alert) {
        try {
            pager.send(pagerApiKey, alert);
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }

    public int nightCoverage(List<Elf> elves) {
        return (int) elves.stream().filter(Elf::isOnNightShift).count();
    }

    private void waitForPager() {
        try {
            Thread.sleep(PAGER_GAP_MILLIS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

```java
package com.christmastown.leakalerts;

import java.util.Set;

public record Elf(String name, int shift) {

    private static final Set<Integer> NIGHT_SHIFTS = Set.of(3, 4);

    public boolean isOnNightShift() {
        return NIGHT_SHIFTS.contains(shift);
    }
}
```

[Java](../../solutions/day08/java/) · [C#](../../solutions/day08/csharp/) · [Kotlin](../../solutions/day08/kotlin/) · [TypeScript](../../solutions/day08/typescript/) · [Python](../../solutions/day08/python/) · [Rust](../../solutions/day08/rust/) · [Scala](../../solutions/day08/scala/)

## Share your experience

- Which bounty were you sure about, and then weren't?
- Did a test go red for a reason you didn't expect? What did you do with it?
- How did it feel to leave the fix for later, until you had seen red?

## If you used an agent

You can assume it was used well if:

- you saw every test red on the starting code before any fix, and read the failure message;
- you can say, for each red test, which report it proves and why;
- the agent did not fix while it tested, and did not touch the pause.

## What to remember

1. **No red test, no bounty, and read beyond the report.** A bug is handled once a test has made it fail on today's
   code, for the reason you name, before the fix.
2. **Look for the edge cases of your system.** A report is one instant: how can this same bug happen again?
3. **Model your failing collaborator,** so you don't discover it in production.
