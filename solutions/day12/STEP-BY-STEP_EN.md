# Day 12: Santa's Workshop Credit Bureau

The bureau has two jobs today: put rehired elves on probation and explain the budget cap to medium-risk elves.
We'll walk through the changes in C#, one failing test at a time. If your agent is doing the typing, there's a
short version for you below.

## Before anything: what does the bureau answer today?

Before you write a test, pick a request and work out what the bureau would do with it today. Where does its answer
differ from what you want?

| Request | Today | Expected |
|---|---|---|
| Rehired elf: 0 years, 8 deliveries, 1 late, asks for 400 | Approved, 400 | Rejected, 0, with a probation notice |
| 3 years, 6 deliveries, 2 late, asks for 350 | Partial, 200, not a word | Partial, 200, with the risk level and cap |
| Same elf, asks for 150 | Approved, 150, not a word | Approved, 150, with the risk level and cap |

**A new requirement changes an answer.** If the test already passes, it won't drive a change.

The brief leaves the wording up to you. Settle on the messages before you put them in a test. The examples below
use "On probation: less than one year of service" and "Accepted but at medium risk, budget capped at 200".

## 1. The rehired elf

Start with what the bureau can already return: the decision and the amount.

```csharp
    [Fact]
    public void Should_reject_rehired_elf_on_probation_whatever_their_old_record()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(AllocationResult.Rejected, decision.Result);
        Assert.Equal(0m, decision.ApprovedBudget);
    }
```

The test expects `Rejected` and gets `Approved`: the old delivery record still wins. Make it pass by checking
probation at the top of `Evaluate`:

```csharp
        if (request.YearsOfService < 1)
            return new AllocationDecision(AllocationResult.Rejected, 0m);
```

*Why:* this example shows exactly which decision needs to change.

## 2. Name the three steps

The tests are green. Now give the three jobs buried in `Evaluate` a name: calculate the score, classify the risk and
make the decision.

```csharp
    public AllocationDecision Evaluate(CraftAllocationRequest request)
    {
        if (request.YearsOfService < 1)
            return new AllocationDecision(AllocationResult.Rejected, 0m);

        var performanceScore = CalculatePerformanceScore(request);

        var riskLevel = ComputeRiskLevel(request, performanceScore);

        return MakeDecision(request, riskLevel);
    }
```

```csharp
    private static string ComputeRiskLevel(CraftAllocationRequest request, double performanceScore)
    {
        return performanceScore switch
        {
            >= 0.8 when request.RequestedBudget <= MaxBudgetForLowRisk => "LOW",
            >= 0.5 => "MEDIUM",
            _ => "HIGH"
        };
    }
```

Run the tests again. They should still pass. Now you can read `Evaluate` from top to bottom without following the
nested branches.

## 3. The elf is told why

```csharp
    [Fact]
    public void Should_tell_rehired_elf_they_are_on_probation()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 0,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Rejected, 0m, "On probation: less than one year of service"),
            decision);
    }
```

The test doesn't compile yet: the constructor takes two arguments. **A compile error is not a red.** Add a `Reason`
parameter with an empty default so the existing calls still work:

```csharp
public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget,
    string Reason = ""
);
```

Run it again. The test now fails because `Reason` is empty. Set the message in the probation branch:

```csharp
            return new AllocationDecision(AllocationResult.Rejected, 0m, "On probation: less than one year of service");
```

*Why:* this test asks for a probation message. Leave low- and high-risk decisions alone.

> ⚠️ "Try again in one year" and "Please contact HR" both sound plausible. Put either in a test and it's now a
> promise the bureau has to keep. Agree on the wording first.

## 4. Give rejection a name

Probation and high risk both mean a refusal and a budget of zero. Put that decision in one place:

```csharp
    public static AllocationDecision Rejected(string reason = "")
        => new(AllocationResult.Rejected, 0m, reason);
```

```csharp
        if (request.YearsOfService < 1)
            return AllocationDecision.Rejected("On probation: less than one year of service");
```

*Why:* the two paths agree on what a rejection means. Only the message differs.

## 5. Explain why the budget was capped

```csharp
    [Fact]
    public void Should_tell_medium_risk_elf_their_budget_was_capped()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 350m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Partial, 200m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }
```

The amount is already right. The test fails because the explanation is missing. Pass the cap in once and use it
for both:

```csharp
    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, $"Accepted but at medium risk, budget capped at {cap}");
```

```csharp
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
```

With the tests green, move the two records into their own files: `AllocationDecision.cs` and
`CraftAllocationRequest.cs`.

*Why:* if the cap changes, the message follows.

## 6. Explain the cap even when the full budget is approved

Tinker asks for 150 this time. The bureau grants the full amount, but Tinker still needs to know the risk level
and the cap.

```csharp
    [Fact]
    public void Should_tell_medium_risk_elf_their_cap_even_when_request_fits_under_it()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Tinker",
            Project: "Robotic Reindeer",
            RequestedBudget: 150m,
            YearsOfService: 3,
            DeliveredProjectsLastYear: 6,
            LateDeliveriesLastYear: 2
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(
            new AllocationDecision(AllocationResult.Approved, 150m, "Accepted but at medium risk, budget capped at 200"),
            decision);
    }
```

The test fails on the missing message. Add the approved decision and use the same message for both outcomes:

```csharp
    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, MediumRiskReason(cap));

    public static AllocationDecision ApprovedAtMediumRisk(decimal budget, decimal cap)
        => new(AllocationResult.Approved, budget, MediumRiskReason(cap));

    private static string MediumRiskReason(decimal cap)
        => $"Accepted but at medium risk, budget capped at {cap}";
```

```csharp
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? AllocationDecision.ApprovedAtMediumRisk(request.RequestedBudget, MaxBudgetForMediumRisk)
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
```

*Why:* run this test on its own before adding the second branch. A message on the capped decision doesn't tell
you anything about the approval.

## 7. What happens at exactly one year?

Try the Day 10 trick: before you add the next test, change `YearsOfService < 1` to `< 2`. The suite still passes,
even though the bureau now puts an elf with exactly one year of service on probation.

```csharp
    [Fact]
    public void Should_not_put_elf_on_probation_after_one_year_of_service()
    {
        var request = new CraftAllocationRequest(
            ElfName: "Sprocket",
            Project: "Clockwork Nutcracker",
            RequestedBudget: 400m,
            YearsOfService: 1,
            DeliveredProjectsLastYear: 8,
            LateDeliveriesLastYear: 1
        );

        var decision = _bureau.Evaluate(request);

        Assert.Equal(new AllocationDecision(AllocationResult.Approved, 400m), decision);
    }
```

Run the new test with `< 2` still in place. It should fail. Restore `< 1` and run the suite again.

*Why:* this test protects a rule that already works. The deliberate break shows the test can catch a regression.

## Agentic TDD: the short version

Use the same examples in the same order. Your agent writes and runs the code; you decide what the next test should
prove and when it's time to make it pass. Try this:

```text
Let's do TDD, one test at a time. Before you write a test, tell me the example and why you expect the test
to fail. Wait for my OK. Then write it, run it and show me what failed. Wait for me to say why it failed
before you write the fix. Change only what you need to make that test pass.
```

- **Agree on the example** in the bureau's terms before the agent writes the test.
- **Say why the test failed** before the agent writes the fix. Check that the failure is the one you expected.
- **Review the diff.** Which changes made the test pass? Which ones just tidied up? Set the rest aside.

As on Day 7, agree on the next step before the agent takes it. If the agent comes back with both rules and a green
suite, ask to see one test fail before the fix goes in. If you keep typing the same instruction, try the annex.

## Going further

Got ten more minutes? Switch modes for one more rule: a rehired elf with a mentor gets a fixed budget of 100 for
their first project. Would you put that exception inside the probation check or next to it?

## You should end up with

`src/SantasWorkshopCreditBureau/AllocationDecision.cs`:

```csharp
namespace SantasWorkshopCreditBureau;

public record AllocationDecision(
    AllocationResult Result,
    decimal ApprovedBudget,
    string Reason = ""
)
{
    public static AllocationDecision Rejected(string reason = "")
        => new(AllocationResult.Rejected, 0m, reason);

    public static AllocationDecision Partial(decimal cap)
        => new(AllocationResult.Partial, cap, MediumRiskReason(cap));

    public static AllocationDecision ApprovedAtMediumRisk(decimal budget, decimal cap)
        => new(AllocationResult.Approved, budget, MediumRiskReason(cap));

    private static string MediumRiskReason(decimal cap)
        => $"Accepted but at medium risk, budget capped at {cap}";
}
```

`src/SantasWorkshopCreditBureau/CreditBureau.cs`:

```csharp
namespace SantasWorkshopCreditBureau;

public enum AllocationResult { Approved, Partial, Rejected }

public class CreditBureau
{
    private const decimal MaxBudgetForLowRisk = 500m;
    private const decimal MaxBudgetForMediumRisk = 200m;
    private const int MinDeliveriesForGoodScore = 5;
    private const double MaxLateRatioForGoodScore = 0.2;

    public AllocationDecision Evaluate(CraftAllocationRequest request)
    {
        if (request.YearsOfService < 1)
            return AllocationDecision.Rejected("On probation: less than one year of service");

        var performanceScore = CalculatePerformanceScore(request);

        var riskLevel = ComputeRiskLevel(request, performanceScore);

        return MakeDecision(request, riskLevel);
    }

    private static AllocationDecision MakeDecision(CraftAllocationRequest request, string riskLevel)
    {
        return riskLevel switch
        {
            "LOW" => new AllocationDecision(AllocationResult.Approved, request.RequestedBudget),
            "MEDIUM" => request.RequestedBudget <= MaxBudgetForMediumRisk
                ? AllocationDecision.ApprovedAtMediumRisk(request.RequestedBudget, MaxBudgetForMediumRisk)
                : AllocationDecision.Partial(MaxBudgetForMediumRisk),
            _ => AllocationDecision.Rejected()
        };
    }

    private static string ComputeRiskLevel(CraftAllocationRequest request, double performanceScore)
    {
        return performanceScore switch
        {
            >= 0.8 when request.RequestedBudget <= MaxBudgetForLowRisk => "LOW",
            >= 0.5 => "MEDIUM",
            _ => "HIGH"
        };
    }

    private static double CalculatePerformanceScore(CraftAllocationRequest request)
    {
        double performanceScore;
        if (request.DeliveredProjectsLastYear == 0)
            performanceScore = 0.0;
        else
        {
            var lateRatio = (double)request.LateDeliveriesLastYear / request.DeliveredProjectsLastYear;
            var deliveryScore = request.DeliveredProjectsLastYear >= MinDeliveriesForGoodScore ? 1.0 : 0.5;
            var punctualityScore = lateRatio <= MaxLateRatioForGoodScore ? 1.0 : 0.0;
            var seniorityBonus = request.YearsOfService >= 10 ? 0.2 : 0.0;

            performanceScore = (deliveryScore + punctualityScore) / 2.0 + seniorityBonus;
        }

        return performanceScore;
    }
}
```

The request record also has its own file, `CraftAllocationRequest.cs`. `CreditBureauTests.cs` has the five original
tests and the five new ones. Find the full solution for your stack:

- [C#](csharp)
- [Java](java)
- [Kotlin](kotlin)
- [TypeScript](typescript)
- [Python](python)
- [Rust](rust)
- [Scala](scala)

## Share your experience

- Did any test pass sooner than you expected? What did you do with it?
- What went through your mind when the test for the probation message wouldn't compile?
- If you used an agent, when did you let it carry on, and when did you stop it?

## Recap

**If you used an agent, check your last cycle:** can you name the example you agreed on, explain why the test
failed and point to the change that made it pass?

### What to remember

1. **A test for a new behaviour should fail first.** Get it to compile, then check that the assertion fails for
   the reason you expected.
2. **The failing test sets the scope.** Make it pass. Leave the next rule for its own test, and tidy up while
   the suite is green.
3. **In agentic TDD, the agent types and you steer.** Agree on the example, check the failure and review the fix
   before you move on.

## Annex: instructions you can reuse

If you keep repeating the same instruction, put it in `AGENTS.md`. Keep the coding conventions in a separate file
so you can point the agent to examples from this code.

`AGENTS.md`:

```markdown
# AGENTS.md

Read [coding conventions](docs/coding-conventions.md) before changing code.

## Agentic TDD

You write and run everything. I decide the boundary and agree each example.

1. Propose the next example: inputs, expected answer, the sentence of the README it comes from,
   and why the code fails it today. Wait for my OK.
2. Write one test for it and run it. Report the failure: the assertion, expected and actual,
   and the reason in one sentence. Wait until I echo the reason back before you write any code.
   If it fails for another reason than the one we agreed, fix the test or ask me.
3. Make it pass with the smallest change. Nothing the test doesn't ask for.
4. Refactor if the cycle left a mess, with every test green, and no new behaviour.
   Follow the coding conventions. When I refactor by hand or ask for a refactoring, add the rule
   behind it to the coding conventions, with the example from this code.
5. Stop and report: the red, the files changed, what you were tempted to add.

- Never edit a test to make it pass.
- The code is not a requirement: roadmaps, TODOs and comments are not part of the brief.
- Never guess a business rule: ask.
```

`docs/coding-conventions.md`:

```markdown
# Coding conventions

## The shape of a decision

- `Evaluate` reads as the steps of the decision, in order: guards, then score, then risk level, then decision. Each
  step is one call to a named method (`CalculatePerformanceScore`, `ComputeRiskLevel`, `MakeDecision`).
- A rule that ends the evaluation whatever the record (probation) is a guard clause at the top of `Evaluate`, with an
  early `return`.
- A step that needs no state is a `private static` method that takes what it needs and returns its result.

## Explicit concepts

- Name a concept by triangulation: once two places build the same shape, give it a name. One place is not enough.
  Probation and high risk both build a rejection that grants 0, so the rejection became a concept.
- A concept of a record is a static factory named after it: `AllocationDecision.Rejected(reason)`. Its parameters
  are only what varies between the places, optional when some places don't have it.
- When two fields of a decision say the same value, a factory takes it once and builds both:
  `AllocationDecision.Partial(cap)` sets the budget to the cap and puts the cap in the message. No number is written
  twice, so a new cap can't leave a stale message.

## Files

- One record per file, named after it: `AllocationDecision.cs`, `CraftAllocationRequest.cs`. Once a record grows
  members (its factories), it leaves the bureau's file.

## Readable code

- Prefer a `switch` expression with relational patterns (`>= 0.8 when ...`, `>= 0.5`, `_`) over nested `if`/`else`.
- No comments in the code. Reasons go in the test names.
```

Next time you refactor something by hand, ask yourself what you'd want the agent to do the same way. Add that rule,
with an example, to the conventions.
