# Day 05: Learn and use a new stack

Alberon can wait a little longer for his quota report. Pick one test from your stall at the Stack Market and see how much of it you can explain. Here’s the route through the C# stall.

## Before anything: read a green test with your tutor

```csharp
        Assert.Equal(["Doll Shop"], WorkshopQuota.WorkshopsUnderQuota([Adj("Doll Shop", 30)]));
```

In xUnit, the expected answer comes first. Change `30` to `50`, leave the expected answer alone, and predict what you’ll see. Run the test. The empty list in the failure message tells you that a workshop right on quota is left out. Put `30` back.

**You write the tests.** A useful question for your tutor: “I know what this test checks. How does the runner know it’s a test?” Look for `[Fact]` above the method.

## 1. Make the order visible

```csharp
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 10), Adj("Doll Shop", 20), Adj("Kite Shop", 30)]);

        Assert.Equal(["Doll Shop", "Kite Shop", "Train Shop"], result);
```

Run this example before changing the report. All three workshops qualify, but Train comes out first. Sort the names and run it again. In C#, `.Order(StringComparer.Ordinal)` gives these names a consistent order regardless of the machine’s language settings.

*Why:* With three different workshops and no returns, the red test asks you to learn just one operation.

## 2. Count the workshop, not the entry

```csharp
        var result = WorkshopQuota.WorkshopsUnderQuota(
            [Adj("Train Shop", 30), Adj("Kite Shop", 60), Adj("Train Shop", 30), Adj("Kite Shop", -25)]);

        Assert.Equal(["Kite Shop"], result);
```

Run it with only the sort in place. Train appears twice, but its two entries add up to 60: it shouldn’t appear at all. Kite’s return brings its total down to 35. Removing duplicate names would still leave Train on the list.

If you can do the arithmetic but don’t know the LINQ syntax, ask your tutor: “Can you show me how to total receipts per shop?” Then put the receipt example aside and write the workshop query yourself.

```csharp
            .GroupBy(a => a.Workshop)
            .Where(g => g.Sum(a => a.Units) < Quota)
            .Select(g => g.Key)
```

*Why:* After `GroupBy`, each item is a workshop’s group of entries. That’s where a comparison with the quota makes sense.

## The final code

```csharp
namespace ChristmasTown.Quota;

public static class WorkshopQuota
{
    private const int Quota = 50;

    public static IReadOnlyList<string> WorkshopsUnderQuota(IReadOnlyList<Adjustment> adjustments) =>
        adjustments
            .GroupBy(a => a.Workshop)
            .Where(g => g.Sum(a => a.Units) < Quota)
            .Select(g => g.Key)
            .Order(StringComparer.Ordinal)
            .ToList();
}
```

[Java](../../solutions/day05/java/) · [C#](../../solutions/day05/csharp/) · [Kotlin](../../solutions/day05/kotlin/) · [TypeScript](../../solutions/day05/typescript/) · [Python](../../solutions/day05/python/) · [Rust](../../solutions/day05/rust/) · [Scala](../../solutions/day05/scala/) · [Prolog](../../solutions/day05/prolog/)

## Share your experience

- Which skills did you use to learn the stack? Share one thing they helped you understand.
- What did you like about writing a test in this stack?

## What to remember

Start with a test you can explain. Change one example at a time so you know what made it fail. When you know what you mean but don’t know how to say it in this stack, that’s a good moment to ask your tutor.
