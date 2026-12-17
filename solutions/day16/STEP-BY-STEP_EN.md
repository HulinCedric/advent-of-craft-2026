# Day 16: Elf Payroll, the union decides

An elf works 40 hours at 14.00 an hour. Why does Friday's payslip say 570.00 instead of 560.00? And why isn't it 580.00?

Juniper should be able to answer that from the scenarios alone. They're the report Alberon promised the union.

## Step 1: Reuse Alberon's first scenario

Try replacing "standard" with "night shift" in Alberon's `When`. The test runner can't find a matching step. It only knows the exact phrase "the standard run".

Make the run name a parameter. In C#, `Runs` matches `"(standard|night shift|peak season|overtime)"`:

```csharp
[When($"^the {Runs} run pays the elf for Christmas week$")]
public void TheRunPaysForChristmasWeek(string run) => PayFor(run, ChristmasWeek);

[When($"^the {Runs} run pays the elf for an ordinary week$")]
public void TheRunPaysForAnOrdinaryWeek(string run) => PayFor(run, OrdinaryWeek);
```

Put "standard" back and run the tests. Alberon's original scenario should still pass, and you can now use the same step for all four runs.

## Step 2: Article 2, why 570.00?

The elf earns 40 × 14.00 = 560.00. Only the **first 20 paid hours** earn the supplement, so add 20 × 0.50 = 10.00.

Give each article its own `Rule:` in the union's words. Start with the 40-hour example, then try exactly 20 hours:

```gherkin
Rule: Article 2, in Christmas week the standard, night shift and peak season runs pay a supplement of 0.50 per paid hour, on the first 20 paid hours

  Scenario: An elf with more than 20 paid hours gets the supplement on 20 of them
    Given a day elf paid 14.00 an hour who logged 40 hours
    When the standard run pays the elf for Christmas week
    Then the elf is paid 570.00

  Scenario: An elf with exactly 20 paid hours gets the supplement on all of them
    Given a day elf paid 14.00 an hour who logged 20 hours
    When the standard run pays the elf for Christmas week
    Then the elf is paid 290.00
```

Would a flat 10.00 bonus pass both examples? Yes. Try **12 hours**. The elf should get 168.00 plus 6.00, or **174.00**.

Run the examples and check that they fail because the supplement is missing. Get the standard run passing first. When you reach the night shift run, extract the calculation they share:

```csharp
internal static class ChristmasSupplement
{
    private const double PerPaidHour = 0.50;
    private const double OnFirstPaidHours = 20;

    public static double For(double paidHours, Week week) =>
        week.HasChristmasEve() ? PerPaidHour * Math.Min(paidHours, OnFirstPaidHours) : 0;
}
```

Let each run work out how many hours it pays (up to 40 for standard and night shift, 48 for peak season). Add the supplement after any bonuses. Here's the standard run:

```csharp
var amount = hours * elf.BaseRate + ChristmasSupplement.For(hours, week);
```

Check the exceptions too: overtime and on-call pay get no supplement.

**Read the scenario titles aloud.** Could Juniper tell which promise would be broken if a test failed? A table of elf IDs and totals makes her do the maths herself.

## Step 3: Article 3, is 8 hours of rest enough?

Start with a night elf who's had 7 hours of rest. The night shift run should refuse payment. Change just one thing: give the elf another hour of rest.

```gherkin
Scenario: A night elf with exactly 8 hours of rest is paid
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf had 8 hours of rest
  When the night shift run pays the elf for Christmas week
  Then the elf is paid 542.00
```

Now put the same elf on call. Would even 10 hours be enough?

```gherkin
Scenario: A night elf on call stays under Article 1
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf is on call
  And the elf had 10 hours of rest
  When the night shift run pays the elf for Christmas week
  Then the elf is refused under Article 1
```

No. Article 1 requires **11 hours** on call. That's why the last line says *which article* refused payment. A simple "refused" could pass for the wrong reason.

In all three regular runs, handle on-call elves first. Then check `NightRest` before the weekly cap. Check that a day elf and an elf on the overtime run can still be paid after 7 hours of rest.

## Step 4: Article 4, take Christmas Eve out of the week

Go back to the first payslip. Same elf, same hours, different week:

```gherkin
Rule: Article 4, weeks without Christmas Eve are paid as before

  Scenario: No supplement in an ordinary week
    Given a day elf paid 14.00 an hour who logged 40 hours
    When the standard run pays the elf for an ordinary week
    Then the elf is paid 560.00
```

There's the original 560.00. Try the night elf with 7 hours of rest too. In an ordinary week, the night shift run pays 532.00. The golden master already checks ordinary pay. These two examples let Juniper see what stayed the same.

**Check your tests:** temporarily change `<` to `<=` in `NightRest`. The 8-hour example should fail. Undo the change and run the whole suite.

**You can stop here.** Once all four articles pass and the golden master is unchanged, the report is ready for Juniper.

## Going further

Got a few more minutes? Imagine the union renegotiates on-call pay next December. How many places would you have to edit?

### Step 5: Article 1, calculate on-call pay in one place

Article 1 says "whatever run pays them". Try a night elf on the **standard** run. Which decides the multiplier, the elf's shift or the run?

```gherkin
Scenario: A night elf on call is paid three times their rate, even by the standard run
  Given a night elf paid 12.50 an hour who logged 40 hours
  And the elf is on call
  When the standard run pays the elf for Christmas week
  Then the elf is paid 1500.00 on call
```

It's the shift: 40 × 12.50 × 3 = 1500.00. Move the multipliers out of the four runs and into `OnCallPay`. Here's the final version, using the `Payout` type we'll introduce in step 7:

```csharp
internal static class OnCallPay
{
    private const double MinimumRestHours = 11;
    private const double DayMultiplier = 2.0;
    private const double NightMultiplier = 3.0;

    public static Payout? PayoutFor(Elf elf, Week week)
    {
        if (!(elf.OnCall && week.HasChristmasEve()))
        {
            return null;
        }
        if (elf.RestHours < MinimumRestHours)
        {
            return new Payout.Refused("Not enough rest for " + elf.Id);
        }
        return new Payout.Paid(OnCall(elf, week));
    }

    private static Pay OnCall(Elf elf, Week week)
    {
        var multiplier = elf.WorksNights ? NightMultiplier : DayMultiplier;
        return new Pay(elf.Id, week, elf.LoggedHours * elf.BaseRate * multiplier, "ON-CALL");
    }
}
```

Run the same scenarios again. The payslips should be identical.

### Step 6: Round once, in `Pay`

Every run repeats the same rounding calculation. Before moving it into `Pay`, write a unit test that checks what happens at half a cent and just below it:

```csharp
[Theory]
[InlineData(0.125, 0.13)]
[InlineData(0.124, 0.12)]
[InlineData(456.0, 456.0)]
public void APayIsRoundedHalfUpToTheCent(double amount, double rounded)
{
    var pay = new Pay("e11", AnyWeek, amount, "REG");

    Assert.Equal(rounded, pay.Amount);
}
```

```csharp
public record Pay(string ElfId, Week Week, double Amount, string Kind)
{
    public double Amount { get; } = Math.Floor(Amount * 100.0 + 0.5) / 100.0;
}
```

### Step 7: A refusal is an outcome, not an exception

If an elf hasn't had enough rest, payroll has done its job by refusing payment. Let the caller see both possible outcomes in `Payout`:

```csharp
public abstract record Payout
{
    private Payout() { }

    public sealed record Paid(Pay Pay) : Payout;

    public sealed record Refused(string Reason) : Payout;
}
```

Here's how `NightRest` returns a reason. `null` means this check passed, so the run can move on:

```csharp
internal static class NightRest
{
    private const double MinimumRestHours = 8;

    public static Payout? RefusalFor(Elf elf, Week week) =>
        week.HasChristmasEve() && elf.WorksNights && elf.RestHours < MinimumRestHours
            ? new Payout.Refused("Not enough night rest for " + elf.Id)
            : null;
}
```

What about an invalid contract? All four runs must refuse it, even though the Christmas agreement never mentions it. Use one unit test for all four:

```csharp
[Theory]
[MemberData(nameof(EveryRun))]
public void EveryRunRefusesAnElfWithoutAValidContract(IPayrun payrun)
{
    var noContract = new Elf("e11", "Cocoa", 0, 38, 14, false, false);

    var payout = payrun.PayoutFor(noContract, AnyWeek);

    var refused = Assert.IsType<Payout.Refused>(payout);
    Assert.Equal("No valid contract for e11", refused.Reason);
}
```

That's the two testing loops in practice. The scenarios tell you whether you've kept the agreement. The unit tests help you change how the code works while those promises stay the same.

### Step 8: The order of the checks, written once

Read `??` as "if there's no decision yet, try the next check". Every run starts with the contract, then on-call pay:

```csharp
internal static class EveryRun
{
    public static Payout? PayoutFor(Elf elf, Week week) =>
        Contract.RefusalFor(elf)
        ?? OnCallPay.PayoutFor(elf, week);
}
```

Only the three regular runs go on to check night rest and the weekly cap before calculating pay:

```csharp
internal static class RegularRun
{
    public static Payout PayoutFor(Elf elf, Week week, Func<Elf, Week, Pay> regularPay) =>
        EveryRun.PayoutFor(elf, week)
        ?? NightRest.RefusalFor(elf, week)
        ?? WeeklyCap.RefusalFor(elf)
        ?? new Payout.Paid(regularPay(elf, week));
}
```

Now you can read the standard run and see exactly how it gets to 570.00:

```csharp
/// <summary>Regular weekly run.</summary>
public class StandardPayrun : IPayrun
{
    private const double HoursPerWeek = 40;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var amount = hours * elf.BaseRate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

**Watch out for `SupportsSupplement()`.** If overtime needs a switch to turn off part of a shared base class, try calling `EveryRun` directly instead. Overtime can skip the regular checks altogether.

## Where would you make next December's change?

If Juniper negotiates a supplement on the first 25 hours, update the examples under Article 2 and change `OnFirstPaidHours` in `ChristmasSupplement`. The three runs can stay as they are.

| Rule | One place |
|---|---|
| Article 1, on call | `OnCallPay` |
| Article 2, supplement | `ChristmasSupplement` |
| Article 3, night rest | `NightRest` |
| Article 4, other weeks | each rule above does nothing outside Christmas week |
| What every run checks first | `EveryRun` |
| What the regular runs check | `RegularRun` |
| A refusal | `Payout` |
| Rounding | `Pay` |

<details>
<summary>Compare the other three runs and the two remaining checks (C#)</summary>

```csharp
/// <summary>Weekly run for the elves working nights.</summary>
public class NightShiftPayrun : IPayrun
{
    private const double HoursPerWeek = 40;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate + NightDifferential;
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

```csharp
/// <summary>Weekly run during the peak season (November and December).</summary>
public class PeakSeasonPayrun : IPayrun
{
    private const double HoursPerWeek = 48;
    private const double SeasonalBonus = 1.1;
    private const double NightDifferential = 0.8;

    public Payout PayoutFor(Elf elf, Week week) => RegularRun.PayoutFor(elf, week, RegularPay);

    private static Pay RegularPay(Elf elf, Week week)
    {
        var hours = Math.Min(elf.LoggedHours, HoursPerWeek);
        var rate = elf.BaseRate * SeasonalBonus;
        if (elf.WorksNights)
        {
            rate += NightDifferential;
        }
        var amount = hours * rate + ChristmasSupplement.For(hours, week);
        return new Pay(elf.Id, week, amount, "REG");
    }
}
```

```csharp
/// <summary>Pays the timesheets that the regular runs refuse because they are above the weekly cap.</summary>
public class OvertimePayrun : IPayrun
{
    private const double DayMultiplier = 1.5;
    private const double NightMultiplier = 2.0;

    public Payout PayoutFor(Elf elf, Week week) =>
        EveryRun.PayoutFor(elf, week)
        ?? new Payout.Paid(OvertimePay(elf, week));

    private static Pay OvertimePay(Elf elf, Week week)
    {
        var rate = elf.BaseRate * (elf.WorksNights ? NightMultiplier : DayMultiplier);
        return new Pay(elf.Id, week, elf.LoggedHours * rate, "OT");
    }
}
```

```csharp
internal static class Contract
{
    public static Payout? RefusalFor(Elf elf) =>
        elf.BaseRate <= 0 ? new Payout.Refused("No valid contract for " + elf.Id) : null;
}
```

```csharp
internal static class WeeklyCap
{
    public const double Hours = 48;

    public static Payout? RefusalFor(Elf elf) =>
        elf.LoggedHours > Hours ? new Payout.Refused("Timesheet above weekly cap for " + elf.Id) : null;
}
```

</details>

Read all 20 scenarios: [C#](../../solutions/day16/csharp/tests/ElfPayroll.Acceptance/Features/ChristmasWeek.feature) · [Java](../../solutions/day16/java/src/test/resources/acceptance/christmas-week.feature)

Browse the full solution: [C#](../../solutions/day16/csharp/) · [Java](../../solutions/day16/java/)

## Share your experience

- Which words in the agreement did you and your agent read differently?
- Which limit did you almost miss?
- Which change made you nervous? What helped you trust it?

## Recap

**You can assume the AI was used well if...**

- You could explain each scenario title to Juniper without opening the code.
- You saw the tests for missing behaviour fail for the right reason.
- You checked your agent's examples against the exact limits in the agreement.
- You spotted the second copy of a calculation and decided where it belonged.
- You used unit tests to guide the redesign while the scenarios kept passing.

**What to remember**

- Write one `Rule:` per article. Use the agreement's words so you and your agent can spot where your interpretations differ.
- Test the exact limits: 20 paid hours and 8 hours of rest.
- Keep each rule in one place so even a bigger redesign takes less work and carries less risk.
- When the union changes a rule, start with a scenario. When you change the design, start with a unit test.

One question for Alberon and Juniper: if an elf has too little rest **and** exceeds the weekly cap, which reason should appear on the refusal? Send them that question along with any others the agreement leaves open.
