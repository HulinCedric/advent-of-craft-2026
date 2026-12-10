![Day 11: Elf Payroll](img/card-en.webp)

# Day 11: Elf Payroll

## The Scenario

Friday is almost payday for the working elves!

Santa and Alberon are arguing again. Payslips go out in two days, and the elves' union wants **on-call pay for Christmas Eve** on this year's payroll.

Santa: "Ask the agent. It's a small change. And the union is still negotiating, so more rules will come. Better to be quick."
Alberon: "More rules? On *this* thing? No, nobody touches this rusty code until it's simpler. And before the next ticket!"

Your challenge is to ship the rule, and to leave the payroll in a state where Alberon can sleep at night.

**The actual requirement is simple:**

> In a week that includes Christmas Eve (December 24), an elf marked as on call is paid the on-call way by
> **whichever run would normally pay them**:
> - every hour on the timesheet is paid, at double the base rate (day shift) or triple (night shift);
> - no seasonal bonus, no night differential, no weekly cap;
> - less than 11 hours of rest and the elf is **refused**: the run fails like for the weekly cap;
> - the payslip label is `ON-CALL`.
>
> Every other elf and every other week is paid exactly as before.

**What the union is negotiating (not a requirement yet):**

> In a week that includes Christmas Eve, the standard, night-shift and peak-season runs pay **0.50 more per hour**,
> added at the very end, after the seasonal bonus and the night differential.
> Overtime doesn't get it, and neither do the elves paid the on-call way.

Santa says it will probably come. Alberon says it will come for sure, and then another one after.

## Your Task (35 minutes)

**Read** → **Ship the rule** → **Cost the next rule** → **Make it cheaper** → **Read it back**

- The tests are green. A golden master records what the four runs pay today and fails if anything changes.
- The test roster already has a week that includes Christmas Eve. The rule comes with its own test.
- Costing the next rule means picturing it, not building it: what would the code look like if you added it now?
- How far you go to make it cheaper is yours to decide: safe steps, the golden master green, a commit each time. Not
  finishing is fine; a full rewrite is not.
- At the end, you can explain each run top to bottom and say which rules it applies.
- **The trap:** the rule is small, and more are coming. What does your change make harder next time?

## Hints (if stuck)

<details><summary>Hint 1</summary>

Count the places you must touch to add the rule. Is that number what you expected?
</details>

<details><summary>Hint 2</summary>

Look at the combinations of the boolean arguments, and at the ones that can never happen. What would the four runs look like if each one was written on its own, with no shared method?
</details>

## How to play

1. **Open the code with your agent:** Santa says it's a small change, and the agent will gladly make it. What the
   payroll looks like afterwards is your call.
2. **Do the challenge** in 35 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** how many places the next rule would touch, before and after
   your changes, and what the code showed you on the way.
4. **Compare** your four runs with the other crafters'.

## Getting started

[Java](../../exercises/day11/java/README.md) · [C#](../../exercises/day11/csharp/README.md) · [Kotlin](../../exercises/day11/kotlin/README.md) ·
[TypeScript](../../exercises/day11/typescript/README.md) · [Python](../../exercises/day11/python/README.md) · [Rust](../../exercises/day11/rust/README.md) ·
[Scala](../../exercises/day11/scala/README.md)
