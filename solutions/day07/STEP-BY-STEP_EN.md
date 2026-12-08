# Day 07: Pair with an agent

The requirement is about three lines of code.   

But the exercise is not about the code: it is about how you and an agent get there together.  
Your skill and your steps can differ, and that is fine.

## Before anything: write the agreement

You wrote a skill that starts with one rule:

> Before touching any file, the driver states the next step in one sentence and the navigator says go.
> One step is small enough to commit on its own.

Here is a short skill that does the job. Yours may add a timer, a question before every action, or handoff notes.

The skill is first co-created with an agent using the *skill-creator* skill and the above prompt or using your own conversation.   
A sample of skill could be that:

```markdown
---
name: pair-with-agent
description: Pair-program with the user in explicit driver and navigator roles. Use when the user says "let's pair", "you drive" or "my turn".
---

Before touching any file, the driver states the next step in one sentence and the navigator says go.
One step is small enough to commit on its own.

Roles (ask at the start: "Who's driving, you or me?", and state them out loud once agreed):
- Driver: makes the change, runs the tests after each one, asks when something is ambiguous.
- Navigator: sets the direction, reviews every change, explains mistakes instead of silently fixing them.

Roles change only when both sides agree. If the user, while driving, asks you to just do it, ask:
"Want to switch roles?"
Tests are green before and after every step.
Before roles switch, the driver commits. End the commit message with `[driver: human]` or `[driver: agent]`.
```

Notice what the rule costs you: you cannot just say "do it". It restrains you, and that is the point. You will
see below that it also scopes you better.  
**++Don't leave anything implicit.++** 

Everything should be stated as a rule. The agent should not bypass or try to do it on its own if he's navigating.

## 1. Round 1: you drive, extract the total

You start as the driver, so you feel the change in your own hands. The starting `printLoad` weighs, prints and
decides in one go:

```java
static void printLoad(List<Gift> gifts) {
    double total = 0;
    for (Gift g : gifts) {
        total += g.kg();
        System.out.println(g.name() + " " + g.kg() + "kg");
    }
    if (total > 500) {
        System.out.println("OVERLOAD");
    } else {
        System.out.println("OK " + total);
    }
}
```

We noticed one thing immediately: responsibilities are mixed together in one function - the printing of the weight, the calculation of the total and the overload verdict.

The limit cannot change cleanly until the computation is separated from the printing. So the first step is not the
feature. Say it in one sentence ("I extract the total from the loop"), get a go, do it, run the tests, commit:

```java
static double totalWeight(List<Gift> gifts) {
    return gifts.stream().mapToDouble(Gift::kg).sum();
}
```

`[driver: human]`. Why this step: it makes the real change easy. *Make the change easy, then make the easy change.*

**A note:** the extraction keeps the running `total` and re-assigns it after the loop. The tests stay
green, so nothing complains, but the change is half-done. 

The navigator's job is to read the diff against the step's intent, not to trust the green bar. If needs be, the navigator can ask a breaking mutation in the code to verify a test is red. (never trust a green test)

## 2. Round 2: the agent drives, isolate the rule

Time to swap. Now you navigate. The agent states its step ("I move the decision into its own method"),  
you say go, it does it, runs the tests and commits with `[driver: agent]`:

```java
static boolean isOverloaded(double totalKg, int reindeerCount) {
    return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
}
```

Why this step: the rule now lives in one place that is easy to read and easy to test. Look at how the agent
behaved. Asked for one sentence and one commit, it did not rewrite the class. It made one small, reviewable change.

## 3. Round 3: the feature, in three lines

With the computation and the rule apart, the requirement is a signature and a constant:

```java
static final double LIMIT_PER_REINDEER_KG = 100;
```

```java
static void printLoad(List<Gift> gifts, int reindeerCount) {
    gifts.forEach(g -> System.out.println(g.name() + " " + g.kg() + "kg"));
    double total = totalWeight(gifts);
    if (isOverloaded(total, reindeerCount)) {
        System.out.println("OVERLOAD");
    } else {
        System.out.println("OK " + total);
    }
}
```

The old flat limit is a team of 5. The existing tests move to `printLoad(gifts, 5)` and keep their meaning.

**A refactoring variation - the strangler:** keep the old `printLoad(gifts)` as an overload that delegates with 5 reindeer, move
the tests over one by one, then delete the overload. It is slower and safer, which is right when the method is
public and might have other callers. If you stop in the middle, leave a `// HANDOFF:` comment so the next driver
knows it is unfinished.

## 4. Round 4: tests for the new behaviour

One test per new behaviour, a bigger team and a smaller team:

```java
@Test
void theLimitGrowsWithTheTeam() {
    String out = capture(List.of(new Gift("piano", 600)), 9);

    assertEquals("piano 600.0kg\nOK 600.0\n", out);
}

@Test
void aSmallTeamOverloadsSooner() {
    String out = capture(List.of(new Gift("piano", 400)), 3);

    assertEquals("piano 400.0kg\nOVERLOAD\n", out);
}
```

Watch out for tests that vanish. "All tests stay green" is also satisfied by deleting them. If you merge or remove
some, check that the boundary cases (exactly the limit, just above, a smaller team) are still covered.

A little bit of refactoring and you should end up with.

```java
public class SleighLoad {

    static final double LIMIT_PER_REINDEER_KG = 100;

    static double totalWeight(List<Gift> gifts) {
        return gifts.stream().mapToDouble(Gift::kg).sum();
    }

    static boolean isOverloaded(double totalKg, int reindeerCount) {
        return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
    }

    static void printLoad(List<Gift> gifts, int reindeerCount) {
        gifts.forEach(g -> System.out.println(g.name() + " " + g.kg() + "kg"));
        
        double total = totalWeight(gifts);

        String verdict = isOverloaded(total, reindeerCount) ? "OVERLOAD" : "OK " + total;

        System.out.println(verdict);
    }
}
```

## 5. Read your history

Run `git log`. You should see, in order: the refactoring commits, then the feature commit, each ending with a
`[driver: ...]` trailer. If you can explain every commit in one sentence, the pairing worked.

## 6. Share your experience

- How was your experience pairing?
- Where did the agent do well? Where did you disagree?
- How did you feel driving?

# Final Recap

## You can assume the AI was used well if...

- It **asked who was driving** instead of assuming, and the roles were said out loud.
- As **driver**, it did one announced step and stopped. The rule is what keeps it from the big rewrite.
- As **navigator**, it **disagreed**: it challenged a suggestion to inline `totalWeight` because `total` is also
used by the `OK` message, and the human agreed. A navigator that only says "go" is a rubber stamp.
- It **ran the tests** after each step and reported the result.
- It **never took over**: when the human, driving, wanted the agent to just do it, the answer was a question,
"want to switch roles?", not a silent takeover.

## What to remember

1. **Pairing with an agent needs an explicit agreement.** Roles, one rule, swaps by consent. It restrains you,
and it scopes you better: you always know whose turn it is and what the next step is.
2. **Smaller steps give you feedback from the agent when you drive, and keep it modest when it drives.** An agent
asked for one announced step is much less inclined to make a big change, which is exactly what you want on a
complex algorithm change.
3. **Disagreement is part of the learning.** The friction between a driver and a navigator, human or agent, is where understanding happens. Embrace it.

