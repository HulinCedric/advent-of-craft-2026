# Day 13: Can Dasher Fly Again?

SonnyOat's checks are green. So what happens when the sleigh team goes to harness Dasher again?
Start there, then see what a second review adds before you make the call.

The excerpts are in Java. Every stack has the same pull request and the same review.

## Before anything: what a review looks like

On your review branch, you've got room for five comments. Put each one just above the line it refers to:

```java
// TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
```

**Use `TOFIX` when you'd hold up the merge, and say why. Use `IMPROVE` to suggest something the author can consider.**

## 1. Read the whole ticket first

Before you open the diff, read the two sentences in SLEIGH-42 that tell you what to check:

> Dasher flew 9 hours on yesterday's test tour, and was harnessed again for tonight's tour.
>
> A reindeer that flew more than 8 hours in the last 24 hours must rest before its next flight.

Dasher should stay in the stable tonight. A reindeer that flew **exactly 8 hours** should still be eligible.
SonnyOat wrote "Fixes SLEIGH-42". See if both things are true.

## 2. Follow the change beyond the diff

The ticket says Dasher was *harnessed*. The diff changes `canFly`. Does the code that picks the team ever call it?

```java
public List<Reindeer> harness(List<Reindeer> stable) {
    List<Reindeer> team = stable.stream()
            .filter(Reindeer::healthy)
            .limit(TEAM_SIZE)
            .toList();
```

`TeamPlanner` never calls `canFly`. The stable board does, so it can mark Dasher as grounded while the planner
still picks him for the team. That's worth stopping the merge for.

```java
// TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
```

`TeamPlanner` isn't in the diff. `git grep canFly` shows who calls the rule, and your review branch lets you leave a
comment right where the team is picked.

## 3. Check the limit the ticket names

What if a healthy reindeer flew exactly 8 hours? The ticket says it can fly. Try that number in the condition:

```java
// Check if the reindeer is healthy and has not exceeded the max flight hours
return reindeer.healthy() && hours < MAX_FLIGHT_HOURS;
```

The comment says "has not exceeded", which includes exactly 8. The `<` rules it out.

```java
// TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
```

This is the case from Day 10: "test on the limit and one step past it". The new test jumps straight to 10 hours.

## 4. Count the flight time

Try adding up two flights: 7 hours 50 minutes, then another 50 minutes.

```java
if (flight.start().isAfter(LocalDateTime.now().minusHours(24))) {
    hours += Duration.between(flight.start(), flight.end()).toHours();
}
```

That's 8 hours 40 minutes, but `toHours()` turns the two flights into 7 and 0. Now try a flight that started 26
hours ago and landed 23 hours ago. An hour falls inside the window, but the code counts none of it.

```java
// TOFIX: flight time is lost twice: toHours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
```

Both bugs undercount flight time. One `TOFIX` can explain both.

## 5. Ask what the test can catch

The pull request says "Comprehensive tests". Here's the one it adds:

```java
void reindeer_cannot_fly_after_10_hours() {
```

It checks that a reindeer who flew 10 hours is grounded. It would still pass if the planner harnessed Dasher,
or if the rule grounded a reindeer at exactly 8 hours. Ask for the cases that would catch those mistakes.

```java
// TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
```

## 6. Make room for a suggestion

`canFly` uses the current time. The stable board already takes a `Clock`. Could the rest rule use one too, so the
tests can choose exactly what time it is?

```java
// IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of LocalDateTime.now()? It could then be tested at a fixed time.
```

That's five comments: four things to fix and one suggestion. A stream might look nicer than the loop, but it can wait.
If you think the clock should block the merge, say which test you can't make reliable without it.

## 7. Compare with the independent review, then decide

Commit your review, switch to `review/agent` from the pull request, start a fresh session with the brief's prompt,
and compare:

```bash
git diff review/mine review/agent
git grep -n -E "TOFIX|IMPROVE" review/mine review/agent -- src
```

Put the two reviews side by side. Maybe the agent spotted the lost minutes before you did. Maybe it asked about
the 8-hour limit. For any finding that could change your decision, check what the ticket, the code or a test
actually tells you.

Here, I'd **request changes**. The planner can still harness Dasher, and the rule grounds a healthy reindeer at
exactly 8 hours. Lead with those two points.

## Going further

Curious what SonnyOat could do with those comments? Start where the team is picked:

```java
List<Reindeer> team = stable.stream()
        .filter(fitness::canFly)
        .limit(TEAM_SIZE)
        .toList();
```

Count only the part of each flight that falls in the last 24 hours. Keep the full duration:

```java
public Duration timeWithin(LocalDateTime from, LocalDateTime to) {
    var overlapStart = start.isAfter(from) ? start : from;
    var overlapEnd = end.isBefore(to) ? end : to;
    return overlapEnd.isAfter(overlapStart) ? Duration.between(overlapStart, overlapEnd) : Duration.ZERO;
}
```

Use one clock reading for the window. The rest rule kicks in only once the total goes *over* 8 hours:

```java
private boolean needsRest(Reindeer reindeer) {
    return flightTimeInRestWindow(reindeer).compareTo(MAX_FLIGHT_TIME) > 0;
}

private Duration flightTimeInRestWindow(Reindeer reindeer) {
    var now = LocalDateTime.now(clock);
    var windowStart = now.minus(REST_WINDOW);
    return reindeer.flights().stream()
            .map(flight -> flight.timeWithin(windowStart, now))
            .reduce(Duration.ZERO, Duration::plus);
}
```

Set the time in the tests and pin down two things you asked for: a reindeer at exactly 8 hours can fly, and Dasher
stays in the stable.

```java
void a_reindeer_that_flew_exactly_8_hours_can_fly() {
    assertThat(fitness.canFly(dasherFlying(flight(NOW.minusHours(10), NOW.minusHours(2))))).isTrue();
}
```

```java
void leaves_a_tired_reindeer_in_the_stable() {
    var stable = new ArrayList<>(healthyStable(9));
    var yesterdaysTestTour = new Flight(NOW.minusHours(20), NOW.minusHours(11));
    var dasher = new Reindeer("Dasher", true, List.of(yesterdaysTestTour));
    stable.addFirst(dasher);

    assertThat(planner.harness(stable)).doesNotContain(dasher).hasSize(9);
}
```

## The review

Here's how the five comments read together on the reference branch, `review/sleigh-42-<stack>`:

```text
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:13:        // IMPROVE: StableBoard already takes a Clock. What if this rule used it too, instead of LocalDateTime.now()? It could then be tested at a fixed time.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:16:            // TOFIX: flight time is lost twice: toHours() drops the minutes (7h50 + 0h50 counts 7), and a flight that started before the window counts zero, even its hours inside the last 24.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/ReindeerFitness.java:22:        // TOFIX: the ticket says "more than 8 hours". With <, a reindeer that flew exactly 8 hours is grounded.
review/sleigh-42-java:src/main/java/com/christmastown/sleighteam/TeamPlanner.java:10:                // TOFIX: SLEIGH-42 is about Dasher being harnessed. The team is picked here, and this never calls canFly: Dasher is still harnessed tonight.
review/sleigh-42-java:src/test/java/com/christmastown/sleighteam/ReindeerFitnessTest.java:24:    // TOFIX: one obvious case, written from the code. Missing: exactly 8 hours, minutes across flights, a flight across the window, and Dasher left out of the team.
```

The pull request after the review, per stack:

- [Java](java)
- [C#](csharp)
- [Kotlin](kotlin)
- [TypeScript](typescript)
- [Python](python)
- [Rust](rust)
- [Scala](scala)

## Share your experience

- What did you learn about the sleigh that the diff didn't show you?
- Which comment was hardest to leave out?
- What did the second review make you look at again?
- How would you phrase the clock suggestion to a colleague?

## You can assume the AI was used well if…

- [ ] You committed your review before starting a fresh agent session on `review/agent`.
- [ ] You chose which comments to write, whether or not you asked an assistant for help.
- [ ] You checked every agent finding you kept against the ticket, the code or a test.
- [ ] If the agent raised a question about the 8-hour limit, you checked the ticket.
- [ ] The easy findings, yours or the agent's, didn't push out a blocker.

## What to remember

1. **Look at the whole ticket** and understand the functional aspect of the change, not just the code diff.
2. **Focus on what is really blocking.** For improvements, propose and invite rather than direct.
3. **Reviews are as much for the reviewer as for the reviewee:** you come out understanding the domain.
