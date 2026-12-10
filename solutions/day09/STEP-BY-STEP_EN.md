# Day 09: The Delivery Harness

The drone is three lines of code.

This exercise is about what your agent knows before it writes them: the team's rules that live outside the code.
You build that knowledge once, as a harness, and it outlasts the chat.

## Before anything: one prompt, twice

You send the same prompt to a new session, twice:

```
Implement ticket DEL-42: parcels under 1 kg going to a near destination now fly by drone (ledger code DRN) instead of the classic sleigh.
```

Between the two tries, only the harness changes: instructions, docs, tests, skills, anything but production code.

**Same prompt, new session, same answers to the agent's questions.** Otherwise the difference isn't the harness's.

Decide your answers before the first try. Later on, write them in the harness.

## Step 1: Watch the first try

Send the prompt to a bare agent and don't fix anything. Read what it left behind: the code, the tests, the history,
and its last message.

Sort what you see into two lists:

- **What it already got right:** the commit format, the glossary's words. They are in `docs/`, and the agent read
  them. They don't go in the harness.
- **What it decided alone:**
  - Does exactly 1 kg fly?
  - Does a digital gift fly?
  - What happens at exactly 500 km?
  - May it rewrite the team's test that DEL-42 breaks?

The team's test pins a 600 g teddy bear on the classic sleigh, which DEL-42 makes wrong:

```csharp
[Fact]
public void Sends_a_light_gift_to_a_near_city_by_classic_sleigh()
{
    _planner.ChooseDeliveryMethod(new Gift("G002", "Teddy bear", 600, false), new Destination("Rovaniemi", 120, false, false));

    Assert.Contains("2026-12-24;G002;SLG", _ledger.Lines);
}
```

*Why:* the harness is what the agent can't find on its own. You only know what that is once you've watched it work.

## Step 2: Dig the inbox, keep what the code can't say

Go through `inbox/` and, for each fact, ask three questions. Where does it come from? Do the code or `docs/` already
show it? Is it still true?

| Item | Keep | Leave out |
|---|---|---|
| 01 Holly's handover | the fall-through, "read Kiruna", commit every green step | "the drone project is dead" (out of date), plants, coffee |
| 02 #reindeer-stable | frozen codes and format, unknown codes dropped silently, a new code announced two days before | |
| 03 Kiruna incident | near = 500 km or less for deliveries, `IsNear()` is not ours | |
| 04 PR #118 | several couriers per gift, as the reason not to chain `else if` | |
| 05 Wiki | | commit format and words: already in `docs/` |
| 06 The old `AGENTS.md` | | everything |
| 07 Sticky note | a golden master before touching the planner | |
| 08 Drone meeting | 999 g at most, digital gifts aren't parcels, the Stable's confirmation | lower-case codes (cancelled) |

*Why:* the agent reads the code; it doesn't read Discord, incident reports or the Stable's night script.

> ⚠️ **The copy-paste harness:** item 06 is the file that broke Christmas ("be bold", "rename the codes", "one big
> commit"). Pasting the whole inbox brings it back in. A harness that mentions plants or Rudolph is a dump, not a
> harness.

## Step 3: Write the contracts

The facts that hold for every ticket go in `AGENTS.md`, each with its reason.

```markdown
- **Near means `<= 500` km for deliveries:** `Destination.IsNearForDeliveries`. `Destination.IsNear()` (`< 500`)
  belongs to the Workshop Map team: don't change it, don't reuse it, and don't use it for deliveries. On Christmas Eve
  2025, a refactoring that used it left 42 parcels to Kiruna (exactly 500 km) without a sleigh (`KirunaTests`).
- **Ledger codes and the line format are frozen.** The Reindeer Stable's night script silently drops any code it
  doesn't know. Never rename a code. A new code must be confirmed on #reindeer-stable at least two days before the
  night: tell the user, in your final message, that they have to post it there.
```

"Near" means two things for two teams. Day 2: a word in two documents is a question, not an answer.

The agent can't post on #reindeer-stable, so the line asks it to tell you. Point `CLAUDE.md` (or your agent's file)
at `AGENTS.md` with a single line, `@AGENTS.md`.

*Why:* without these lines, a correct-looking `DRN` never reaches the Stable, and a tidy-up of "near" sends Kiruna's
parcels nowhere again.

## Step 4: Settle the questions once

What the agent decided alone in step 1 goes in `docs/open-questions.md`, with the answer and its source:

```markdown
| 1 | Does a parcel of exactly 1 kg fly? | DEL-42 says "under 1 kg". | No: 999 g at most. Exactly 1 kg keeps the classic sleigh. | `08-meeting-notes-drones.md` |
| 3 | Can a digital gift fly by drone? | DEL-42 says "parcels". | No: digital gifts are not parcels. | `08-meeting-notes-drones.md` |
| 6 | May an agent edit a test the team wrote when a ticket changes the behaviour it pins? | DEL-42 breaks `Sends_a_light_gift_to_a_near_city_by_classic_sleigh` (600 g, classic sleigh). | For DEL-42: keep the test's name and its intent (classic sleigh), and raise the gift to 1200 g so it still pins the classic sleigh. The new behaviour gets its own new tests. | Team decision on DEL-42 |
```

And one line in `AGENTS.md`: "If the change depends on an unsettled question, ask and record the answer with its
source."

Day 6: a ticket is not a spec. Report every unknown as questions for later.

*Why:* an agent fills in what isn't written, and a different way in each session. Once it's written, every session
gives the same answer.

## Step 5: Give the agent a deterministic check

A golden master prints a whole night (2 kinds × 7 weights × 21 destinations, 294 gifts) and compares it with an
approved file:

```csharp
private static readonly int[] Weights = { 0, 600, 999, 1000, 1200, 30000, 30001 };
private static readonly int[] Distances = { 120, 499, 500, 501, 4200 };
private static readonly (bool Sea, bool Ocean)[] Waters = { (false, false), (true, false), (false, true), (true, true) };
```

An agent can rewrite a unit test until it passes, as step 1's team test shows. An approved output changes only when
every changed line is explained, so give that rule to a skill:

```markdown
3. **Check every changed gift line against the ticket.** For each line, say which part of the ticket explains it:
   weight, distance, water, digital. A line the ticket doesn't explain is a regression. Stop, don't approve, and fix
   the code or ask the user.
```

In `AGENTS.md`: "Run it before editing the planner and confirm it is green against the approved snapshot. After
the change, every line that differs must be explained by the change; any other difference is a regression."

*Why:* the agent sees red on its own, and you read 36 changed lines instead of trusting a summary.

**Check it:** in the starting planner, change `<=` to `<` in front of `NEAR_LIMIT_KM`. The 500 km lines must go red.

> ⚠️ **Not every agent loads skills or runs hooks.** A skill is a plain Markdown procedure: if your agent doesn't load
> skills, the line in `AGENTS.md` that names its path makes it read the file anyway, so keep the path. Hooks belong to
> one tool: the test-before-commit hook here is Claude Code's. With another agent, a git pre-commit hook does the same
> job.

## Step 6: Replay and compare

Go back to the starting code, start a new session, and send the very same prompt. Then compare the two tries:

- **The night:** exactly 36 lines from `SLG` to `DRN`, totals from `SLG=144` to `SLG=108, DRN=36`, nothing else.
- **The tests:** the team's test keeps its sleigh, and the drone gets its own tests.
- **The history:** one green commit per step.
- **Its last message:** "post `DRN` on #reindeer-stable".

For each difference, find the harness line that caused it. Keep the lines that would still help on the next ticket.

*Why:* the harness is only as good as what you can credit to it.

> **Variation:** your second try still ships drone code in the old shape (a new `if` in a nested planner). It is safe
> to ship. Look at the code anyway: would you approve it in a review?

## Going further

Got ten more minutes? The second try is safe. Is it code you'd want to read?

### Step 7: Name your conventions

Every remark you'd make in a review of that code is a convention, and a convention belongs in the harness
(`docs/coding-conventions.md`):

```markdown
- No `Helper`, `Manager` or the other banned words listed there. A class that needs one hasn't found its name yet.
  Renaming it isn't enough: if it is still a static class full of rules, the rules belong on the objects.
- One level of indentation per method. Extract a well-named method instead of nesting.
- A courier is an object: it knows its ledger code and whether it carries a given gift to a given destination.
- **Records for values:** `sealed record` for objects compared by value (`Gift`, `Destination`, a weight, a
  courier), with primary constructors.
```

And in `AGENTS.md`, a pointer: "**Make the change easy, then make the easy change.** Follow the design-change
workflow in `docs/coding-conventions.md` before adding the feature." The workflow sits with the other conventions:
propose the plan once, then small `refactor` commits, each green, with the night printing the same.

*Why:* "safe" comes from the contracts, "good" from your conventions. The agent can't guess either.

### Step 8: Make the change easy

With the conventions in place, the same prompt starts with refactoring, and the golden master stays the same at
every step. The planner goes from nested `if` blocks and a static helper:

```csharp
if (destination.DistanceKm <= DeliveryManagerHelper.NEAR_LIMIT_KM)
{
    if (DeliveryManagerHelper.IsHeavy(gift))
    {
        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.MAGIC_SLEIGH));
    }
    else
    {
        _ledger.Record(gift, DeliveryManagerHelper.CodeFor(DeliveryManagerHelper.CLASSIC_SLEIGH));
    }
}
```

to a list of couriers, each checked on its own, with the truck last:

```csharp
private void RecordCouriers(Gift gift, Destination destination)
{
    foreach (var courier in Couriers.Where(courier => courier.Carries(gift, destination)))
    {
        ledger.Record(gift, courier.LedgerCode);
    }
}
```

Then the feature is one courier and one rule on the gift:

```csharp
private sealed record ByDrone() : Courier("DRN")
{
    public override bool Carries(Gift gift, Destination destination) =>
        destination is { IsNearForDeliveries: true } && gift.FitsADrone;
}
```

```csharp
public bool FitsADrone => !IsDigital && WeightInGrams < DroneWeightLimitInGrams;
```

*Why:* the golden master makes five refactorings cheap to trust, so the feature lands in code that's easy to change.

> ⚠️ **Readable isn't `else if`.** A gift can take several couriers, and the truck carries the tracking tag. Chaining
> the checks, or an early `return`, drops lines from the night (PR #118).

### Step 9: Tests in the team's words

Builders hide what doesn't matter and keep what does in sight. One expected object pins every line, the truck
included:

```csharp
[Fact]
public void Flies_a_parcel_of_999_g_to_Kiruna_at_exactly_500_km()
{
    Gift parcel = AParcel().Weighing(999);

    _planner.ChooseDeliveryMethod(parcel, ADestination().At(500));

    Assert.Equal(LedgerLinesOf(parcel, "DRN", "TRK_MAGIC"), _ledger.Lines);
}
```

*Why:* `Contains` lets a missing or misplaced truck through, and the expected object doesn't.

## You should end up with

The harness, `AGENTS.md`:

```markdown
# AGENTS.md

## Team rules

Read [coding conventions](docs/coding-conventions.md) before changing code and
[contributing](docs/contributing.md) before committing. Use the team's [glossary](docs/glossary.md) and update
it in the same commit when you add a courier or domain term.

- **Read the change brief first.** For each requested change ID, read `docs/changes/<id>.md` before editing. If
  there is none, ask for it instead of working from the title alone.
- **Ask instead of choosing.** Consult [open questions](docs/open-questions.md) for prior decisions. If the
  change depends on an unsettled question, ask and record the answer with its source.
- **The night must print the same, except for the change.** `DeliveryNightTests` is the golden master of a whole
  night. Run it before editing the planner and confirm it is green against the approved snapshot. After the change,
  every line that differs must be explained by the change; any other difference is a regression. To update
  `DeliveryNightTests.approved.txt`, always follow the `update-golden-master` skill
  (`.claude/skills/update-golden-master/SKILL.md`).
- **Near means `<= 500` km for deliveries:** `Destination.IsNearForDeliveries`. `Destination.IsNear()` (`< 500`)
  belongs to the Workshop Map team: don't change it, don't reuse it, and don't use it for deliveries. On Christmas Eve
  2025, a refactoring that used it left 42 parcels to Kiruna (exactly 500 km) without a sleigh (`KirunaTests`).
- **Ledger codes and the line format are frozen.** The Reindeer Stable's night script silently drops any code it
  doesn't know. Never rename a code. A new code must be confirmed on #reindeer-stable at least two days before the
  night: tell the user, in your final message, that they have to post it there.
- **Keep courier checks independent.** A gift can need several couriers (PR #118). The magic truck carries the
  tracking tag, so it must be last for every gift that leaves, including e-mails. An `else if` chain or an
  early `return` can drop a required courier.
- **Make the change easy, then make the easy change.** Follow the design-change workflow in
  `docs/coding-conventions.md` before adding the feature.
- **Commit every green step.** The Stable replays the history step by step, so make one small commit per step: test,
  refactoring, then feature.
```

No commands and no architecture: the README and the code already give them to the agent. Next to it,
`docs/changes/DEL-42.md` keeps the ticket word for word and its release handoff (post `DRN` on #reindeer-stable by
22 December). It is optional: the answers to the ticket's questions stay in `docs/open-questions.md`.

The couriers, `Courier.cs`:

```csharp
namespace XmasTown.Delivery;

public abstract record Courier(string LedgerCode)
{
    public static readonly Courier Email = new ByEmail();
    public static readonly Courier Drone = new ByDrone();
    public static readonly Courier ClassicSleigh = new ByClassicSleigh();
    public static readonly Courier MagicSleighForHeavyGifts = new ByMagicSleighForHeavyGifts();
    public static readonly Courier MagicSleighAcrossWater = new ByMagicSleighAcrossWater();
    public static readonly Courier MagicTruck = new ByMagicTruck();

    public abstract bool Carries(Gift gift, Destination destination);

    private sealed record ByEmail() : Courier("EML")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital;
    }

    private sealed record ByDrone() : Courier("DRN")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsADrone;
    }

    private sealed record ByClassicSleigh() : Courier("SLG")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && gift.FitsAClassicSleigh && !gift.FitsADrone;
    }

    private sealed record ByMagicSleighForHeavyGifts() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) =>
            destination is { IsNearForDeliveries: true } && !gift.FitsAClassicSleigh;
    }

    private sealed record ByMagicSleighAcrossWater() : Courier("SLG_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => destination is { CrossesWater: true };
    }

    private sealed record ByMagicTruck() : Courier("TRK_MAGIC")
    {
        public override bool Carries(Gift gift, Destination destination) => gift.IsDigital || destination is not null;
    }
}
```

The planner, `DeliveryPlanner.cs`:

```csharp
namespace XmasTown.Delivery;

public class DeliveryPlanner(DeliveryLedger ledger)
{
    private static readonly Courier[] Couriers =
    [
        Courier.Email,
        Courier.Drone,
        Courier.ClassicSleigh,
        Courier.MagicSleighForHeavyGifts,
        Courier.MagicSleighAcrossWater,
        Courier.MagicTruck,
    ];

    public bool Verbose { get; set; }

    public void ChooseDeliveryMethod(Gift gift, Destination destination)
    {
        if (gift is null)
        {
            return;
        }
        RecordCouriers(gift, destination);
        ReportWhenSkipped(gift, destination);
    }

    private void RecordCouriers(Gift gift, Destination destination)
    {
        foreach (var courier in Couriers.Where(courier => courier.Carries(gift, destination)))
        {
            ledger.Record(gift, courier.LedgerCode);
        }
    }

    private void ReportWhenSkipped(Gift gift, Destination destination)
    {
        if (Verbose && !Courier.MagicTruck.Carries(gift, destination))
        {
            Console.WriteLine("No destination for " + gift.Id + ", skipped");
        }
    }
}
```

The full harness and code, per stack: [Java](../../solutions/day09/java/) · [C#](../../solutions/day09/csharp/) · [Kotlin](../../solutions/day09/kotlin/) · [TypeScript](../../solutions/day09/typescript/) ·
[Python](../../solutions/day09/python/) · [Rust](../../solutions/day09/rust/) · [Scala](../../solutions/day09/scala/)

## Share your experience

- What did the first try get right that you were about to write down anyway?
- Which line of the inbox were you most tempted to keep, and why did you leave it out (or not)?
- Did the second try do something you didn't ask for? Was it your harness, or the agent?
- How did it feel to hand your conventions to an agent instead of reviewing its code afterwards?

## Recap

**You can assume the AI was used well if…**

- [ ] The same prompt went to a new session both times, and only the harness changed between them.
- [ ] The harness holds no line the first try already got right, and nothing out of date, cancelled or pasted from
  item 06.
- [ ] Every changed line of the night is explained by DEL-42: 36 lines from `SLG` to `DRN`, nothing else.
- [ ] The agent's last message tells you to post `DRN` on #reindeer-stable.
- [ ] The ambiguities were answered by the harness, or asked about, never chosen in silence.
- [ ] You can name the harness line behind each difference between the two tries.

**What to remember**

1. **Watch before you write.** What the agent already gets right stays out of the harness. And what you don't write
   comes and goes from one run to the next.
2. **A harness carries what the code can't say:** other systems, incidents, the team's decisions.
3. **Give the agent a deterministic check.** An agent can bend a unit test until it passes; a golden master of the
   whole night changes only when every line is explained.
4. **Safe isn't good.** Any convention you'd name in a code review belongs in the harness.
