# Day 06: Workshops in crisis

WATER-214 says to cut rations when the tank is low. Fair enough. How low?
Keep that question handy when you run the inspection and open Hazel’s emails. The examples below are in C#.

## Before anything: the missing-specs report

Keep a report for Alberon as you go. Here’s one row to start with:

| Rule | Source | How |
|---|---|---|
| Night shift gets 50% more | WATER-214 | multiply the base by 1.5 |

**Every rule points to a message. Everything else is a question.**

## 1. Implement the ticket

The night bonus is clear. "If the stock is low, reduce" is not: whatever number you pick for "low" is a guess.

```csharp
    private const decimal NightShiftFactor = 1.5m;
```

```csharp
        return elf.Shift == Shift.Night ? baseRation * NightShiftFactor : baseRation;
```

A test you wrote yourself can confirm your guess without telling you whether Hazel meant it.

## 2. Run the inspection

Run `WhipAcceptanceTests`. Don't read the failures one by one: group them by what differs.

| What differs | Scenarios |
|---|---|
| role and shift | S01-S04 |
| exactly 30% of the tank | S05 |
| low tanks, odd decimals | S06, S07, S13-S15 |
| almost empty, empty | S08-S10 |
| the forge | S11, S12 |
| a broken sensor, an unknown elf | S16, S17 |

*Why:* the inspection is the source of truth for *what* matters. It never says *why*: the emails do.

> ⚠️ Don't copy an expected value into the code. A rule you can't point to in the emails is a question, not a rule.

## 3. Choose the two critical rules

The WHIP is a *health* inspection. Two rules in the emails are medical:

- the floor: "Never below 1.5 litres. Doc Pepperpot's rule, medical, not negotiable. Even with an empty tank."
- the forge: "Doc Pepperpot says less than 3 litres in that heat is a medical problem."

Rounding costs an elf 0.1 L at most. An apprentice drinking 3 L instead of 2 is waste, not danger.

*Why:* you won't fix everything by Monday. Choose by what hurts an elf, not by what is quick to code.

> Picked the broken sensor instead? Alberon gives you a reason: “A wrong ration is worse than no ration.”
> Put that message in your report.

## 4. Make "low" mean what Hazel said

The floor only shows when the cut goes below 1.5 L. Your guess from step 1 has to become the real rule: under 30% of
the capacity, and proportional (half the ration at 15%).

```csharp
    private const decimal LowStockRatio = 0.30m;
```

```csharp
    private static decimal ReducedForLowStock(decimal ration, Workshop workshop, int stockLitres)
    {
        var threshold = LowStockRatio * workshop.CapacityLitres;
        return stockLitres < threshold ? ration * stockLitres / threshold : ration;
    }
```

```csharp
    // Thread 1 (Hazel, 8 Oct 07:12): low stock means under 30% of the tank's capacity
    [Fact]
    public void No_reduction_at_30_percent_of_capacity_or_above() =>
        Assert.Equal(3.0m, Ration(Role.Craftsperson, Shift.Day, 600));
```

Try `<=` instead of `<`. S05 still gets 3 L: at exactly 30%, `stock / threshold` is 1.
The test tells you what the elf gets. It’s Hazel’s email that says “below.”

## 5. The survival floor

```csharp
    private const decimal SurvivalFloorLitres = 1.5m;
```

```csharp
        return decimal.Round(Math.Max(SurvivalFloorLitres, ration), 1, MidpointRounding.ToZero);
```

`Math.Max` is the floor, applied after the cut. The rounding comes later.

> ⚠️ Reusing `NightShiftFactor` because it's also 1.5: same number, another rule. One is a bonus, the other a medical
> floor.

```csharp
    // Thread 1 (Hazel, 8 Oct 09:05): never below 1.5 L, even with an empty tank
    [Theory]
    [InlineData(60)]
    [InlineData(0)]
    public void Never_below_the_survival_floor(int stock) =>
        Assert.Equal(1.5m, Ration(Role.Craftsperson, Shift.Day, stock));
```

Check: S09 (an empty tank) must give 1.5. If it gives 0.0, a rule from step 1 still hands out whatever is left.

## 6. The forge

Hazel exempts the forge. Santa objects. Alberon decides: the forge keeps its full ration, night bonus included.

Give the exemption a name: it is one of your two critical rules.

```csharp
        if (!IsExemptFromCuts(workshop))
            ration = ReducedForLowStock(ration, workshop, stockLitres);
```

```csharp
    private static bool IsExemptFromCuts(Workshop workshop) => workshop.Kind == WorkshopKind.Forge;
```

```csharp
    // Thread 1 (Hazel, 8 Oct 09:05), Santa objects (thread 2, 9 Oct), Alberon decides (thread 2, 10 Oct 09:15)
    [Theory]
    [InlineData(Shift.Day, 3.0)]
    [InlineData(Shift.Night, 4.5)]
    public void The_forge_is_exempt_from_the_reduction(Shift shift, decimal expected) =>
        Assert.Equal(expected, Ration(Role.Craftsperson, shift, 100, Forge));
```

*Why:* the right source is the one who decides, not the first one who speaks.

> ⚠️ Following Santa alone ("the forge included") keeps S11 and S12 red.

The inspection now passes S01, S02, S05, S06, S08-S12 and S17. The rest stays red, on purpose.

## 7. Write the report

Here’s what we’d hand back to Alberon. If you picked the broken sensor, for example, that row belongs under “Rules implemented” in yours.

```markdown
# WATER-214: missing specs

## Rules implemented
| Rule | Source | How |
|---|---|---|
| Night shift +50%, before any cut | ticket; Hazel, 8 Oct 07:12 and 09:05 | multiply the base by 1.5 |
| Low stock is under 30% of the tank's capacity; the cut is proportional | Hazel, 8 Oct 07:12 | `ration × stock / threshold` |
| Never below 1.5 L, even with an empty tank | Hazel, 8 Oct 09:05 (Doc Pepperpot) | `max(1.5, ration)` after the cut |
| The forge is exempt from the cut | Hazel, 8 Oct 09:05; Santa objects; Alberon decides, 10 Oct 09:15 | skip the cut in a forge |

## Rules left red
| Rule | Source | How |
|---|---|---|
| Before any cut, an apprentice gets 2 L by day, 3 L by night | Hazel, 8 Oct 07:12 | use a 2 L base, then apply the usual night bonus |
| Round down to 0.1 L, never to the nearest | Santa asks, Alberon refuses, 10 Oct 09:15 | round toward zero |
| A negative stock is an error | Alberon, 10 Oct 09:15 | refuse it, don't compute |

## Questions for Alberon
- What if the stock is above the tank's capacity?
- Is an apprentice in the forge exempt too?
- What if a sensor reading is stale?
```

## Going further

Got ten more minutes? Take the rules you left red one by one, each from its source, until all 17 scenarios pass. The
report becomes your checklist.

- Apprentices (Hazel, 8 Oct 07:12):

  ```csharp
      private const decimal CraftspersonBase = 3.0m;
      private const decimal ApprenticeBase = 2.0m;
  ```

  ```csharp
          var baseRation = elf.Role == Role.Apprentice ? ApprenticeBase : CraftspersonBase;
  ```

- A broken sensor (Alberon, 10 Oct 09:15). A negative reading is not a tank, and the refusal has no place in the
  calculator. Hazel already named the concept: "when the stock in a tank falls under 30% of its capacity".

  ```csharp
      public Tank(int capacityLitres, int stockLitres)
      {
          if (stockLitres < 0)
              throw new ArgumentException($"stock must not be negative: {stockLitres}");
          CapacityLitres = capacityLitres;
          StockLitres = stockLitres;
      }
  ```

  ```csharp
      private static decimal ReducedForLowStock(decimal ration, Tank tank)
      {
          var threshold = tank.LitresAt(LowStockRatio);
          return tank.StockLitres < threshold ? ration * tank.StockLitres / threshold : ration;
      }
  ```

  The CLI and the test helper build it: `new Tank(workshop.CapacityLitres, stock)`.

  *Why:* two rules about the same thing make it a concept of its own. The 30% stays with the rations: it is
  Hazel's rule, not the tank's.

- Round down to 0.1 L (Alberon, 10 Oct 09:15): `MidpointRounding.ToZero`, in the floor's line.

  > ⚠️ `Math.Round`, `HALF_UP` or `%.1f` on a raw double give 2.3 and 3.8 instead of 2.2 and 3.7 (S07, S13).

## The final code

You should end up with:

```csharp
public static class RationCalculator
{
    private const decimal CraftspersonBase = 3.0m;
    private const decimal ApprenticeBase = 2.0m;
    private const decimal NightShiftFactor = 1.5m;
    private const decimal LowStockRatio = 0.30m;
    private const decimal SurvivalFloorLitres = 1.5m;

    public static decimal DailyRationLitres(Elf elf, Workshop workshop, Tank tank)
    {
        var ration = BaseRation(elf);
        if (!IsExemptFromCuts(workshop))
            ration = ReducedForLowStock(ration, tank);
        return decimal.Round(Math.Max(SurvivalFloorLitres, ration), 1, MidpointRounding.ToZero);
    }

    private static decimal BaseRation(Elf elf)
    {
        var baseRation = elf.Role == Role.Apprentice ? ApprenticeBase : CraftspersonBase;
        return elf.Shift == Shift.Night ? baseRation * NightShiftFactor : baseRation;
    }

    private static bool IsExemptFromCuts(Workshop workshop) => workshop.Kind == WorkshopKind.Forge;

    private static decimal ReducedForLowStock(decimal ration, Tank tank)
    {
        var threshold = tank.LitresAt(LowStockRatio);
        return tank.StockLitres < threshold ? ration * tank.StockLitres / threshold : ration;
    }
}
```

```csharp
public record Tank
{
    public Tank(int capacityLitres, int stockLitres)
    {
        if (stockLitres < 0)
            throw new ArgumentException($"stock must not be negative: {stockLitres}");
        CapacityLitres = capacityLitres;
        StockLitres = stockLitres;
    }

    public int CapacityLitres { get; }
    public int StockLitres { get; }

    public decimal LitresAt(decimal share) => share * CapacityLitres;
}
```

[Java](../../solutions/day06/java/) · [C#](../../solutions/day06/csharp/) · [Kotlin](../../solutions/day06/kotlin/) · [TypeScript](../../solutions/day06/typescript/) · [Python](../../solutions/day06/python/) · [Rust](../../solutions/day06/rust/) · [Scala](../../solutions/day06/scala/)

## Share your experience

- Which two rules did you choose, and what made them critical for you?
- How did it feel to leave the inspection red on purpose?
- Which question would you ask Alberon first?

## If you used an agent

You can assume it was used well if:

- every rule in the report points to a message you opened yourself;
- the code holds no expected value copied from the inspection;
- the inspection itself was never edited;
- the report ends with questions, not only rules.

## What to remember

- A ticket is not a spec.
- Choose what is critical with the right source of truth: the inspection.
- Report every unknown as questions for later.
