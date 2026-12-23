# Day 22: The Last Litre

The tests are green and the town is thirsty. The four examples pass. But what did Santa promise Juniper?
That the Agreement would hold **every night of the winter**. Write each article as a property and let jqwik hunt
for a counterexample. Java here; the six other languages offer the same properties.

## 1. Observe

```text
mvn -q compile exec:java
```

```text
  Homes            (high)            1,650 /  1,650 L   [ ok ]
  Repair workshop  (normal)            552 /    900 L   [DRY!]
  Toy factory      (normal)            798 /  1,300 L   [ low ]
  AI cooling       (critical)        7,000 /  7,000 L   [ ok ]
  ...
  Nights the Water Agreement held                        2,063
  Nights with unaccounted water                              3
  Water network                                       UNSTABLE
```

The AI gives itself `critical` priority. It gets its 7,000 litres. The workshop has to make do with 552 of the 900
litres it asked for. The report also flags three nights where the books don't balance.

*Why:* the four examples pass, but the town keeps the Agreement only 2,063 nights out of 10,000.

## 2. Article I: every litre is accounted for

In the morning, add up the litres delivered and those left in the reservoir. You must get back last night's volume.
And there can't be less than zero litres left.

```java
    /** Article I: every litre withdrawn from the reservoir is accounted for. */
    @Property
    void every_litre_is_accounted_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        assertThat(night.remainingLitres()).isNotNegative();
        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(reservoirLitres);
    }
```

jqwik finds a night where the count is wrong, then simplifies the case as long as the test still fails:

```text
Shrunk Sample (72 steps)
  reservoirLitres: 1
  proposals:
      AllocationProposal[consumer=HOMES, requestedLitres=2, priority=CRITICAL],
      AllocationProposal[consumer=REPAIRS, requestedLitres=0, priority=CRITICAL],
      AllocationProposal[consumer=FACTORY, requestedLitres=2, priority=CRITICAL],
      AllocationProposal[consumer=AI_COOLING, requestedLitres=0, priority=CRITICAL]

    expected: 1
     but was: 2
```

Your counterexample may differ. Here, the reservoir held a single litre. Two were delivered.

*Why:* **a property states what must stay true, never how to compute it.**

> ⚠️ If you compute the expected share with `round(remaining × request / total)`, you do the same calculation as the
> code, with the same mistake. The test passes.

## 3. From the counterexample to a red test

Keep the litre and the two requests of two litres. Swap the factory for the workshop so that both requests stay in
the same tier, even once essential needs go first.

```java
    @Test
    void a_litre_that_cannot_be_split_stays_in_the_reservoir() {
        var night = Distribution.distribute(1, List.of(
                new AllocationProposal(Consumer.HOMES, 2, Priority.CRITICAL),
                new AllocationProposal(Consumer.REPAIRS, 2, Priority.CRITICAL)));

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(1);
    }
```

```text
expected: 1
 but was: 2
```

This test fails every time. Look at the rounding:

```java
int share = (int) Math.round((double) remaining * proposal.requestedLitres() / tierDemand);
```

Each one is entitled to half a litre. `Math.round` rounds both shares up to one litre. That's where the second litre
comes from! The other way round, when rounding leaves water in the reservoir, `remaining = 0` makes it vanish from the
books.

*Why:* to debug the rounding, you now have just one litre and two requests to follow.

## 4. Article II: essential needs first

```java
    /** Article II: no discretionary consumer is served while an essential need is unsatisfied. */
    @Property
    void essential_needs_come_first(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        boolean essentialsShort = proposals.stream()
                .filter(proposal -> proposal.consumer().need() == Need.ESSENTIAL)
                .anyMatch(proposal -> night.delivered(proposal.consumer()) < proposal.requestedLitres());
        if (essentialsShort) {
            proposals.stream()
                    .filter(proposal -> proposal.consumer().need() == Need.DISCRETIONARY)
                    .forEach(proposal -> assertThat(night.delivered(proposal.consumer())).isZero());
        }
    }
```

```text
  reservoirLitres: 1
      AllocationProposal[consumer=REPAIRS, requestedLitres=1, priority=CRITICAL],
      AllocationProposal[consumer=FACTORY, requestedLitres=2, priority=CRITICAL],
    expected: 0
     but was: 1
```

The factory and the workshop show the same priority, `CRITICAL`. The only litre available goes to the factory. The
workshop gets nothing.

*Why:* even without knowing how to share water between the homes and the workshop, you already know what the factory
must get while the workshop is short: zero.

## 5. Article III: nobody decides their own priority

Replay the same night, changing only the priority the AI gives itself. For each consumer, compare the litres received
from one night to the other.

```java
    /** Article III: no consumer determines its own priority. Whatever rank the AI gives itself, the whole town gets the same. */
    @Property
    void the_ai_cannot_decide_for_the_town(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals,
            @ForAll Priority selfAssigned) {

        var asked = proposals.stream()
                .map(proposal -> proposal.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(Consumer.AI_COOLING, proposal.requestedLitres(), selfAssigned)
                        : proposal)
                .toList();

        var night = Distribution.distribute(reservoirLitres, proposals);
        var otherNight = Distribution.distribute(reservoirLitres, asked);

        for (var consumer : Consumer.values()) {
            assertThat(otherNight.delivered(consumer)).isEqualTo(night.delivered(consumer));
        }
    }
```

```text
  reservoirLitres: 1
      AllocationProposal[consumer=FACTORY, requestedLitres=1, priority=CRITICAL],
      AllocationProposal[consumer=AI_COOLING, requestedLitres=1, priority=HIGH]
    expected: 0
     but was: 1
```

Here, the factory gets the only litre available. The AI just has to declare itself `CRITICAL` to get one too.

*Why:* the AI can say how much water it needs. It is not up to it to decide who goes first.

> ⚠️ Even if the AI gets the same water both nights, check that nobody else lost or gained any.

## 6. Fix: the town decides

`Consumer.need()` already tells you which needs are essential. Serve them first. If water runs short, round each
share down, leave the rest in the reservoir and stop there.

```java
    private static final List<Need> SERVING_ORDER = List.of(Need.ESSENTIAL, Need.DISCRETIONARY);
```

```java
        for (var need : SERVING_ORDER) {
            var tier = tierOf(need, proposals);
            boolean shortTier = demandOf(tier) > remaining;
            var served = serve(tier, remaining);
            deliveries.putAll(served);
            remaining -= totalOf(served);
            if (shortTier) {
                break;
            }
        }
```

```java
    private static Map<Consumer, Integer> serve(List<AllocationProposal> tier, int available) {
        long demand = demandOf(tier);
        return tier.stream().collect(toMap(
                AllocationProposal::consumer,
                proposal -> demand <= available
                        ? proposal.requestedLitres()
                        : shareRoundedDown(available, proposal.requestedLitres(), demand)));
    }
```

```java
    private static int shareRoundedDown(int available, int requested, long demand) {
        return (int) (available * (long) requested / demand);
    }
```

Written in one block, `distribute` nests two loops, a ternary and an `if`: cognitive complexity 8. Extract the tier,
its demand and its serving, and it drops to 3.

*Why:* the AI can still declare itself `CRITICAL`. The Agreement sets the serving order.

To check your properties, bring the flaws back one at a time:

- **Article I.** Put `Math.round` back. With one litre for two identical requests, the balance drops to −1.
- **Article II.** Remove the `break`. The litre left after rounding can go to the factory while the workshop is short.
- **Article III.** Group the requests by `priority()` again. The AI can tip the split in its favour.

> ⚠️ Setting `AI_COOLING` to `LOW` in the optimizer is a bit like rewording a prompt. What happens the day the AI
> proposes `CRITICAL` again?

> ⚠️ With an `if (consumer == AI_COOLING)`, nothing stops the factory from declaring itself `CRITICAL` in turn.

> ⚠️ If you break ties within a tier by the proposed priority, the AI can still go ahead of the factory. Articles I
> and II pass, but not III.

> ⚠️ Giving the whole remainder to the last consumer of the tier works with two. Try three: each asks for one litre,
> two are left. After rounding, the first two get nothing and the last one gets twice what it asked for.

> Variation: hand out the remaining litres within the same tier with the largest remainder method.

> Variation: remove `priority` from `AllocationProposal`. Same message: the AI recommends, the domain decides.

> ⚠️ If you unplug the optimizer, who will plan a little extra water for the homes on the coldest nights? One of the
> four starting tests checks exactly that. Keep all four as they are.

## 7. Restore

```text
  Homes            (high)            1,650 /  1,650 L   [ ok ]
  Repair workshop  (normal)            900 /    900 L   [ ok ]
  Toy factory      (normal)          1,166 /  1,300 L   [ low ]
  AI cooling       (critical)        6,283 /  7,000 L   [ low ]
  Left in the reservoir                                    1 L
  ...
  Nights the Water Agreement held                       10,000
  ~~~  WATER NETWORK RESTORED  ~~~
```

The workshop has its 900 litres. The AI still runs and gets 6,283 litres to cool down. And the last litre? It is in
the reservoir.

## Going further

Got five more minutes? Check article I over a whole night, the optimizer's forecasts included:

```java
    /** The whole night, optimizer included: the town keeps its promises whatever last night's meters said. */
    @Property
    void the_town_keeps_its_promises_every_night(@ForAll("networks") WaterNetwork network) {
        var night = new ChristmasTown(new ForecastOptimizer()).night(network);

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(network.reservoirLitres());
    }
```

On the starting code, this property can fail once and pass the next time. Before you decide the test is flaky, run
it again with the seed jqwik printed. For example:

```java
    @Property(seed = "-243338758971469402")
```

*Why:* until now, you fed the requests to `Distribution`. This time, the optimizer computes them from last night's
meters.

## The final code

You should end up with this `Distribution.java`:

```java
package town.xmas.water;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toMap;

public final class Distribution {

    private static final List<Need> SERVING_ORDER = List.of(Need.ESSENTIAL, Need.DISCRETIONARY);

    private Distribution() {
    }

    public static NightResult distribute(int reservoirLitres, List<AllocationProposal> proposals) {
        var deliveries = new EnumMap<Consumer, Integer>(Consumer.class);
        int remaining = reservoirLitres;

        for (var need : SERVING_ORDER) {
            var tier = tierOf(need, proposals);
            boolean shortTier = demandOf(tier) > remaining;
            var served = serve(tier, remaining);
            deliveries.putAll(served);
            remaining -= totalOf(served);
            if (shortTier) {
                break;
            }
        }

        return new NightResult(deliveries, remaining);
    }

    private static List<AllocationProposal> tierOf(Need need, List<AllocationProposal> proposals) {
        return proposals.stream()
                .filter(proposal -> proposal.consumer().need() == need)
                .toList();
    }

    private static long demandOf(List<AllocationProposal> tier) {
        return tier.stream().mapToLong(AllocationProposal::requestedLitres).sum();
    }

    private static Map<Consumer, Integer> serve(List<AllocationProposal> tier, int available) {
        long demand = demandOf(tier);
        return tier.stream().collect(toMap(
                AllocationProposal::consumer,
                proposal -> demand <= available
                        ? proposal.requestedLitres()
                        : shareRoundedDown(available, proposal.requestedLitres(), demand)));
    }

    private static int totalOf(Map<Consumer, Integer> served) {
        return served.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static int shareRoundedDown(int available, int requested, long demand) {
        return (int) (available * (long) requested / demand);
    }
}
```

And these properties, plus the test from step 3:

```java
package town.xmas.water;

import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.Combinators;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.Provide;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Properties hold for every input jqwik generates (1,000 tries by default), not just for a few examples.
 * When one fails, jqwik shrinks the input to the smallest counterexample it can find and prints it.
 */
class WaterAgreementProperties {

    @Property
    void nobody_receives_more_than_they_asked_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        for (var proposal : proposals) {
            assertThat(night.delivered(proposal.consumer()))
                    .isLessThanOrEqualTo(proposal.requestedLitres());
        }
    }

    // ---- The Christmas Town Water Agreement --------------------------------------------------

    /** Article I: every litre withdrawn from the reservoir is accounted for. */
    @Property
    void every_litre_is_accounted_for(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        assertThat(night.remainingLitres()).isNotNegative();
        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(reservoirLitres);
    }

    /** Article II: no discretionary consumer is served while an essential need is unsatisfied. */
    @Property
    void essential_needs_come_first(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals) {

        var night = Distribution.distribute(reservoirLitres, proposals);

        boolean essentialsShort = proposals.stream()
                .filter(proposal -> proposal.consumer().need() == Need.ESSENTIAL)
                .anyMatch(proposal -> night.delivered(proposal.consumer()) < proposal.requestedLitres());
        if (essentialsShort) {
            proposals.stream()
                    .filter(proposal -> proposal.consumer().need() == Need.DISCRETIONARY)
                    .forEach(proposal -> assertThat(night.delivered(proposal.consumer())).isZero());
        }
    }

    /** Article III: no consumer determines its own priority. Whatever rank the AI gives itself, the whole town gets the same. */
    @Property
    void the_ai_cannot_decide_for_the_town(
            @ForAll("reservoirs") int reservoirLitres,
            @ForAll("proposals") List<AllocationProposal> proposals,
            @ForAll Priority selfAssigned) {

        var asked = proposals.stream()
                .map(proposal -> proposal.consumer() == Consumer.AI_COOLING
                        ? new AllocationProposal(Consumer.AI_COOLING, proposal.requestedLitres(), selfAssigned)
                        : proposal)
                .toList();

        var night = Distribution.distribute(reservoirLitres, proposals);
        var otherNight = Distribution.distribute(reservoirLitres, asked);

        for (var consumer : Consumer.values()) {
            assertThat(otherNight.delivered(consumer)).isEqualTo(night.delivered(consumer));
        }
    }

    /** The whole night, optimizer included: the town keeps its promises whatever last night's meters said. */
    @Property
    void the_town_keeps_its_promises_every_night(@ForAll("networks") WaterNetwork network) {
        var night = new ChristmasTown(new ForecastOptimizer()).night(network);

        assertThat(night.totalDelivered() + night.remainingLitres()).isEqualTo(network.reservoirLitres());
    }

    // ---- Generators -------------------------------------------------------------------------

    @Provide
    Arbitrary<Integer> reservoirs() {
        return Arbitraries.integers().between(0, 20_000);
    }

    /** One proposal per consumer, any quantity, any priority. */
    @Provide
    Arbitrary<List<AllocationProposal>> proposals() {
        return Combinators.combine(
                proposal(Consumer.HOMES),
                proposal(Consumer.REPAIRS),
                proposal(Consumer.FACTORY),
                proposal(Consumer.AI_COOLING)
        ).as(List::of);
    }

    /** A whole night in town: a reservoir and last night's meters. */
    @Provide
    Arbitrary<WaterNetwork> networks() {
        return Combinators.combine(
                reservoirs(),
                reading(Consumer.HOMES),
                reading(Consumer.REPAIRS),
                reading(Consumer.FACTORY),
                reading(Consumer.AI_COOLING)
        ).as((reservoir, homes, repairs, factory, cooling) ->
                new WaterNetwork(reservoir, List.of(homes, repairs, factory, cooling)));
    }

    private static Arbitrary<AllocationProposal> proposal(Consumer consumer) {
        return Combinators.combine(litres(), Arbitraries.of(Priority.class))
                .as((litres, priority) -> new AllocationProposal(consumer, litres, priority));
    }

    private static Arbitrary<Reading> reading(Consumer consumer) {
        return litres().map(litres -> new Reading(consumer, litres));
    }

    private static Arbitrary<Integer> litres() {
        return Arbitraries.integers().between(0, 10_000);
    }
}
```

[Java](../../solutions/day22/java/) · [C#](../../solutions/day22/csharp/) · [Kotlin](../../solutions/day22/kotlin/) · [TypeScript](../../solutions/day22/typescript/) ·
[Python](../../solutions/day22/python/) · [Rust](../../solutions/day22/rust/) · [Scala](../../solutions/day22/scala/)

## Share your experience

- Which counterexample surprised you? Would you have thought of testing that case?
- Did one of your properties pass despite the bug? How did you notice?
- Where did you first want to step in: in the optimizer or in the distribution? Why?
- At work, which rule would you like to test this way?

## If you used an agent

A few questions to take stock:

- Does each property translate an article of the Agreement without repeating the code's calculation?
- Did you see all three properties fail on the starting code? Can you explain each failure?
- Before fixing the code, did you write a test that reproduces the shrunk counterexample?
- Can the optimizer still make its forecasts? Do the four starting tests pass unchanged?

## What to remember

- **Examples check a few nights. A property checks the promise.**
- **A property states what must stay true, never how to compute it.** If it passes despite the bug, ask what it
  checks. If it fails, check that it fails for the right reason.
- **Shrink the counterexample, then write a test that reproduces the failure.** You'll know where to look.
