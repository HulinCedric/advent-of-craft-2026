# Day 21: A New Breach in the Water Network's Architecture

You are going to add a rule that reveals a model leak between two contexts, then translate data at the boundary. The goal is not to replace the alerts: protect the dashboard model without changing its behaviour.

## 1. Verify that the tests see everything except this leak

Run the starting tests and read the architecture rules. They protect water-distribution layers, but their scope does not yet cover the dashboard domain.

```bash
dotnet test
```

*Why*: a green suite only guarantees the boundaries it explicitly selects.

**Harmful detour**: a rule that selects no type can fail without showing which dependency it found. Cover sub-namespaces with `ResideInNamespaceMatching`.

## 2. Make a rule fail for the dashboard

Add a rule that takes every type in `XmasTown.Dashboard.Domain` and forbids it from depending on `XmasTown.WaterDistribution`.

```csharp
[Fact]
public void Dashboard_domain_does_not_depend_on_water_distribution() =>
    Types().That().Are(DashboardDomain)
        .Should().NotDependOnAny(WaterDistribution)
        .Check(Architecture);
```

The test should fail on `AllocationNotificationPolicy`, which imports `WaterAllocation` from distribution.

*Why*: write the expected boundary first, then let the existing dependency produce a red result.

**Variation**: in Java, Kotlin or Python, use ArchUnit, Konsist, `import-linter` or the equivalent contract for your stack. Limit the rule to the dashboard domain or extend it to every sub-domain.

## 3. Give the dashboard its local model

Replace distribution types in `AllocationNotificationPolicy` with a model owned by the dashboard. In the C# reference, `ZoneSupply` carries the information needed for a notification.

```csharp
public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForSupplies(
        IReadOnlyList<ZoneSupply> supplies) =>
        supplies.Select(supply => new Notification(
            supply.Zone,
            supply.Litres,
            supply.Priority)).ToArray();
}

public sealed record ZoneSupply(string Zone, int Litres, string Priority);
```

*Why*: two contexts can share information without sharing their internal types.

**Harmful detour — Moving it to `Shared`**: moving `WaterAllocation` into a common namespace would make dependencies less visible without restoring context independence.

## 4. Translate in the downstream adapter

Translate `WaterAllocation` to `ZoneSupply` in `ConsoleDashboardNotifier`, which implements the distribution port.

```csharp
public Task NotifyAsync(
    IReadOnlyList<WaterAllocation> allocations,
    CancellationToken cancellationToken)
{
    var supplies = allocations
        .Select(allocation => new ZoneSupply(
            allocation.ZoneName,
            allocation.Litres,
            allocation.Priority.ToString()))
        .ToArray();

    foreach (var notification in policy.ForSupplies(supplies))
    {
        output.WriteLine(
            $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
    }

    return Task.CompletedTask;
}
```

Remove the project reference from the dashboard domain to distribution. Run the complete suite: the functional tests must stay green and the output text must stay identical.

*Why*: translation belongs in the downstream adapter, at the point where one context receives another context's data.

**Harmful detour**: translating in distribution's domain or application would change its port and make the other direction depend on dashboard types.

## Going further

Got a few more minutes? Protect the reverse direction too.

Add a rule that forbids water distribution from depending on `XmasTown.Dashboard`. In C#, select `WaterDistribution` and forbid `DashboardContext`.

```csharp
[Fact]
public void Water_distribution_does_not_depend_on_dashboard() =>
    Types().That().Are(WaterDistribution)
        .Should().NotDependOnAny(DashboardContext)
        .Check(Architecture);
```

*Why*: a rule between two contexts must be able to prevent dependencies in both directions.

## Final C# code

You should end up with these main files. Names and types can vary by stack.

### `src/XmasTown.Dashboard.Domain/AllocationNotificationPolicy.cs`

```csharp
namespace XmasTown.Dashboard.Domain;

public sealed class AllocationNotificationPolicy
{
    public IReadOnlyList<Notification> ForSupplies(
        IReadOnlyList<ZoneSupply> supplies) =>
        supplies.Select(supply => new Notification(
            supply.Zone,
            supply.Litres,
            supply.Priority)).ToArray();
}

public sealed record ZoneSupply(string Zone, int Litres, string Priority);

public sealed record Notification(string Zone, int Litres, string Priority);
```

### `src/XmasTown.Dashboard.Adapters/ConsoleDashboardNotifier.cs`

```csharp
using XmasTown.Dashboard.Domain;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.Dashboard.Adapters;

public sealed class ConsoleDashboardNotifier(TextWriter output) : IDashboardNotifier
{
    private readonly AllocationNotificationPolicy policy = new();

    public Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        var supplies = allocations
            .Select(allocation => new ZoneSupply(
                allocation.ZoneName,
                allocation.Litres,
                allocation.Priority.ToString()))
            .ToArray();

        foreach (var notification in policy.ForSupplies(supplies))
        {
            output.WriteLine(
                $"Tableau de bord : {notification.Zone}, {notification.Litres} L ({notification.Priority})");
        }

        return Task.CompletedTask;
    }
}
```

### `tests/XmasTown.Tests/ArchitectureTests.cs`

```csharp
    [Fact]
    public void Dashboard_domain_does_not_depend_on_water_distribution() =>
        Types().That().Are(DashboardDomain)
            .Should().NotDependOnAny(WaterDistribution)
            .Check(Architecture);

    [Fact]
    public void Water_distribution_does_not_depend_on_dashboard() =>
        Types().That().Are(WaterDistribution)
            .Should().NotDependOnAny(DashboardContext)
            .Check(Architecture);
```

Solutions by stack: [C#](../../solutions/day21/csharp), [Java](../../solutions/day21/java), [Kotlin](../../solutions/day21/kotlin), [Python](../../solutions/day21/python), [TypeScript](../../solutions/day21/typescript).

## Share your experience

- When did you realize that the green suite did not mean every context was protected?
- Where did you place the translation, and why does that location belong to that context?
- What surprised you about the difference between sharing information and sharing a model?

## You can assume the AI was used well if

- It revealed the dependency with a red rule before fixing it.
- It verified that the dashboard model reused no distribution type.
- It left the port and functional tests unchanged.
- It ran the complete suite after translation.

## What to remember

- A green suite only protects the boundaries it explicitly covers.
- Each context keeps its own domain model.
- Translation belongs in the downstream adapter.
