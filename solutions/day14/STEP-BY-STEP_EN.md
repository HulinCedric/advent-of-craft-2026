# Day 14: Reindeer Scheduling Service

Sixteen files and 56 tests to sort nine reindeer. Which test would you show the stable master to prove that Rudolph
always leads? Start there. It's much easier to delete code once you know which tests protect the rules.

## Before anything: check tonight's formation

Run the golden master. It runs `Main` and compares the printed formation with the approved file:

```
=== Sleigh Formation ===
  Position 1: Rudolph    (55.0 mph) [LEAD]
  Position 2: Comet      (44.1 mph)
  ...
```

**The output must stay exactly the same.** You can change how `Main` gets the formation, but not what it prints.

Try sorting the reindeer slowest first. Does the golden master fail? Undo the change and run it again.

## 1. Find the sociable tests

As you read each test, ask yourself: if it failed, what would I tell the stable master?

Here's one of six tests in `ReindeerSchedulerServiceTest` that give you a clear answer. Comet is faster, but
Rudolph still leads:

```java
@Test
void shouldPlaceRudolphInLeadEvenWhenHeIsNotTheFastest() {
    SchedulingResult result = service().scheduleTeam(List.of(reindeer("Comet", 44.1), rudolph(30.0)));
    assertEquals("Rudolph", names(result).get(0));
}
```

The other five check that the rest follow in order of speed, unfit reindeer stay behind, teams of one or ten are
rejected, and at least two reindeer are fit to fly.

These tests are **sociable**: they call the same service as `Main` and let the classes behind it work together.
Mark those six and the golden master. These seven tests are your single source of truth.

**Why:** some of the other 49 tests check the same rules again in `DefaultSleighPositionAssignerTest`. Others check
getters, the builder or the event publisher. Don't delete them yet. First find out who uses the code they test.

## 2. No consumer, no code

Start with the comment in the event publisher. We're keeping it just in case. Does anything outside the tests
listen for those events? No. Remove the publisher, the listener, the event type and their tests.

The speed strategy has one implementation, and it returns the speed unchanged:

```java
@Override
public double calculateEffectiveSpeed(Reindeer reindeer) {
    return reindeer.getSpeedRating();
}
```

You can sort by speed directly. Here's the comparator we'll use with the `Reindeer` record from step 4:

```java
private static final Comparator<Reindeer> RUDOLPH_THEN_FASTEST =
        Comparator.comparing((Reindeer r) -> !r.name().equals("Rudolph"))
                .thenComparing(Comparator.comparingDouble(Reindeer::speed).reversed());
```

**Why:** every time you want to know how fast a reindeer is, you have to open another class to find out that
nothing happens there. That's the cost of keeping a strategy "just in case" (YAGNI).

**Why check the name?** The rule says Rudolph leads. A flag would let us put Comet in front. Nobody asked for that.

## 3. One function for the formation

The service asks another class to assign positions, then wraps the answer in a `SchedulingResult`.
Move the rules into one function. It returns the formation or throws an exception explaining why the team can't fly:

```java
public static List<Reindeer> formation(List<Reindeer> team) {
    if (team == null || team.size() < 2 || team.size() > 9) {
        throw new IllegalArgumentException("Team size must be 2-9, got: " + (team == null ? 0 : team.size()));
    }
    List<Reindeer> formation = team.stream()
            .filter(Reindeer::fitForDuty)
            .sorted(RUDOLPH_THEN_FASTEST)
            .toList();
    if (formation.size() < 2) {
        throw new IllegalArgumentException("Not enough fit reindeer for duty, got: " + formation.size());
    }
    return formation;
}
```

In `Main`, call `ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM)`. Run the golden master again.

**Why:** the six tests already cover the rules. Now that nothing calls the position assigner, you can delete it
and its tests.

**Watch out:** if only the tests still call the old API, update them to use the same function as `Main`.

## 4. A reindeer is data

What does the scheduler need to know about a reindeer? Its name, its speed and whether it's fit to fly.
One record is enough:

```java
public record Reindeer(String name, double speed, boolean fitForDuty) {
}
```

Replace `ReindeerFactory` with `STANDARD_TEAM`, the list of nine reindeer flying on Christmas Eve.

**Why:** there's no need for an interface and a builder just to hold three values. The scheduler tests already
exercise the record. Remove the old getter, builder and `equals` tests along with the classes they tested.

**Variation:** if you prefer a domain exception, one exception type can cover all the reasons a team can't fly.

## 5. Adapt the six sociable tests

Keep the six examples together in one test class and call `formation` directly. When a team is rejected, check
the reason too:

```java
@Test
void a_team_of_one_is_refused() {
    var refusal = assertThrows(IllegalArgumentException.class,
            () -> ReindeerScheduler.formation(List.of(fit("Rudolph", 55.0))));
    assertEquals("Team size must be 2-9, got: 1", refusal.getMessage());
}
```

**Why:** a team of one also has fewer than two fit reindeer. If you only check that an exception was thrown,
the test can pass for the wrong reason.

Try changing `team.size() < 2` to `team.size() < 1`. Which message do you get now? Undo the change.

## The final code

Three files instead of sixteen, seven tests instead of 56.

```java
package com.christmastown.scheduling;

public record Reindeer(String name, double speed, boolean fitForDuty) {
}
```

```java
package com.christmastown.scheduling;

import java.util.Comparator;
import java.util.List;

public final class ReindeerScheduler {

    static final List<Reindeer> STANDARD_TEAM = List.of(
            new Reindeer("Rudolph", 55.0, true),
            new Reindeer("Comet", 44.1, true),
            new Reindeer("Prancer", 43.2, true),
            new Reindeer("Dasher", 42.5, true),
            new Reindeer("Donner", 42.0, true),
            new Reindeer("Blitzen", 41.7, true),
            new Reindeer("Dancer", 41.0, true),
            new Reindeer("Cupid", 40.5, true),
            new Reindeer("Vixen", 39.8, true));

    private static final Comparator<Reindeer> RUDOLPH_THEN_FASTEST =
            Comparator.comparing((Reindeer r) -> !r.name().equals("Rudolph"))
                    .thenComparing(Comparator.comparingDouble(Reindeer::speed).reversed());

    private ReindeerScheduler() {
    }

    public static List<Reindeer> formation(List<Reindeer> team) {
        if (team == null || team.size() < 2 || team.size() > 9) {
            throw new IllegalArgumentException("Team size must be 2-9, got: " + (team == null ? 0 : team.size()));
        }
        List<Reindeer> formation = team.stream()
                .filter(Reindeer::fitForDuty)
                .sorted(RUDOLPH_THEN_FASTEST)
                .toList();
        if (formation.size() < 2) {
            throw new IllegalArgumentException("Not enough fit reindeer for duty, got: " + formation.size());
        }
        return formation;
    }
}
```

```java
package com.christmastown.scheduling;

import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Reindeer> formation = ReindeerScheduler.formation(ReindeerScheduler.STANDARD_TEAM);
        System.out.println("=== Sleigh Formation ===");
        for (int i = 0; i < formation.size(); i++) {
            Reindeer r = formation.get(i);
            String label = (i == 0) ? " [LEAD]" : "";
            System.out.printf("  Position %d: %-10s (%.1f mph)%s%n", i + 1, r.name(), r.speed(), label);
        }
    }
}
```

[Scheduler tests (Java)](../../solutions/day14/java/src/test/java/com/christmastown/scheduling/ReindeerSchedulerTest.java)

Full solutions: [Java](../../solutions/day14/java) · [C#](../../solutions/day14/csharp) · [Kotlin](../../solutions/day14/kotlin) · [TypeScript](../../solutions/day14/typescript) · [Python](../../solutions/day14/python) · [Rust](../../solutions/day14/rust) · [Scala](../../solutions/day14/scala)

## Share your experience

- Which test did you hesitate to delete, and what made you decide?
- How did it feel to delete code that worked?
- Where did you stop, and what would you cut next with five more minutes?

## Recap

**If you paired with an agent, who made the decisions?**

- You chose which tests to keep before the agent deleted anything.
- Before removing code, the agent showed you who still used it, if anyone.
- The golden master passed after each change.
- The agent didn't add a method or parameter just for a test.
- It suggested one change at a time. You decided whether to make it.

### What to remember

- **Find the sociable tests.** Together with the golden master, they're your single source of truth.
- **Keep the tests that express a rule.** Rudolph still leads, even if the class that puts him there disappears.
- **No consumer, no code.** Once nothing uses a class, remove it and the tests that only make sense for that class.
- **A model needs no abstraction.** A reindeer is just data here. Test it through the scheduler.
