# Day 15: The Valve in the Wrong Place

You will diagnose a rule leak between the domain and the infrastructure. The goal is not to change the application; make explicit who decides what.

## 1. Reformulate the rule as something verifiable

Write down the facts that trigger the decision, the processing order, and what happens when water runs short.

```text
The network repair workshop goes before non-essential uses.
With 30 litres available, that workshop receives 20 litres before decorations.
A zone never receives more than its demand.
```

*Why*: keeping these facts together prevents an architecture diagram from hiding an unobservable rule.

## 2. Trace the flow without following folders

Follow `DistributionEndpoint` to the inbound port, then every call made by the use case to outbound ports.

```csharp
var candidates = await zones.ListDemandingZonesAsync(cancellationToken);
var allocations = DistributionRule.Plan(candidates, request.AvailableLitres);

await zones.SaveAllocationsAsync(allocations, cancellationToken);
await valves.ApplyAsync(allocations, cancellationToken);
await dashboard.NotifyAsync(allocations, cancellationToken);
```

*Why*: dependency direction matters more than the names of `PrimaryAdapters` and `SecondaryAdapters`.

**Variation**: use a Mermaid map or a call list. Keep the HTTP adapter at the input and storage, valves, and dashboard at the output.

## 3. Compare the contract with the domain

In `IZoneRepository`, distinguish the list of zones from any guarantee about their order.

```csharp
Task<IReadOnlyList<WaterZone>> ListDemandingZonesAsync(
    CancellationToken cancellationToken);
```

The SQL implementation already sorts zones, but the contract does not guarantee it. If another implementation returns zones in a different order, `DistributionRule.Plan` can produce a different result.

*Why*: when a technical implementation decides the order, it implicitly owns a business rule.

**Harmful detour — Trusting the SQL sort**: replacing SQLite or changing its order would make domain behaviour depend on the adapter.

In your proposal, state where this priority should be guaranteed: by a domain rule or an explicit port contract. Justify your choice without changing the application.

## 4. Propose a decision and the test that protects it

A reference decision: the repository reads and translates zones, nothing more, and the domain decides the serving order. The order leaves the `ORDER BY` for `DistributionRule`, and the port no longer has an implicit guarantee to keep.

The test that protects the rule does not go through SQLite. It gives the zones to the domain **in the wrong order**:

```csharp
[Theory]
//          available  repair  decorations
[InlineData(30,        20,     10)]   // partial shortage
[InlineData(15,        15,     0)]    // severe shortage
[InlineData(100,       20,     40)]   // no shortage
public void Repair_workshop_is_served_before_non_essential_uses_whatever_the_input_order(
    int availableLitres, int expectedRepair, int expectedDecorations)
{
    var decorations = new WaterZone("decorations", "Atelier de décorations", 40, ZonePriority.NonEssential);
    var repair = new WaterZone("network-repair", "Atelier de réparation du réseau", 20, ZonePriority.RepairWorkshop);

    var allocations = DistributionRule.Plan([decorations, repair], availableLitres);

    Assert.Equal(expectedRepair, allocations.SingleOrDefault(a => a.ZoneId == "network-repair")?.Litres ?? 0);
    Assert.Equal(expectedDecorations, allocations.SingleOrDefault(a => a.ZoneId == "decorations")?.Litres ?? 0);
}
```

Written today, this test is red on both shortage cases: with 30 litres, decorations are served first. The no-shortage case already passes, as it should. The other two pass as soon as the domain owns the order.

*Why*: the test is named after the rule, not the plumbing. Changing the database or the valve system can neither make it pass nor make it fail.

**Variation**: make the port an explicit contract, "zones already ordered for distribution", protected by an adapter test. It is defensible if you justify it, but then every new adapter has to reimplement the rule.

**Dangerous detour: moving the `OrderBy` without a test.** Removing the sort from the repository alone breaks the rule: without `ORDER BY`, zones come back in insertion order. The domain sort and its test ship together.

## Going further

Got a few more minutes? Take the proposal all the way to the domain model.

If the domain decides the order, it can also decide **who takes part**. Today, `WaterZone` mixes a zone (stable) with its current demand, and the "demand > 0" filter exists twice: a SQL `WHERE` and a `continue` in `DistributionRule`.

```csharp
public sealed class DemandingZones : IEnumerable<DemandingZone>
{
    public static DemandingZones From(IEnumerable<WaterZone> zones) => ...; // keeps only the zones that ask for water, sorted in serving order
}

public static IReadOnlyList<WaterAllocation> Plan(DemandingZones demands, int availableLitres)
```

- **The compiler protects the rule**: `Plan` no longer accepts any list; the only way in sorts itself.
- **A category, not an integer**: `ZonePriority { NonEssential = 0, RepairWorkshop = 1 }` hides the order in numeric values. An explicit list, from the first category served to the last, reads like the business rule. Changing the order touches one line, and a forgotten category is an error, not a guess.
- **The adapter's responsibility shrinks**: `ListDemandingZonesAsync` becomes `ListZonesAsync`, because "demanding" is a business notion.

*Why*: each type carries a rule the brief asks you to protect. It is more types for a small domain, and that is the price of a rule no adapter can break anymore.

## Share your experience

- Where did the architecture seem correct even though its contract was still ambiguous?
- Which trade-off did you propose between domain priority and port guarantee?
- What surprised you about the distinction between technical adapters and business rules?

## What to remember

- Reformulate the business rule as verifiable facts before drawing the architecture.
- Distinguish ports from adapters by following dependency direction.
- In your proposal, justify where to guarantee priority without implicitly depending on the SQL sort.
