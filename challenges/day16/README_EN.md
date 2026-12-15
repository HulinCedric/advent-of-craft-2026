![Day 16: Elf Payroll, the union decides](img/card-en.webp)

# Day 16: Elf Payroll, the union decides

## The Scenario

Tuesday night. After two days of meetings, Santa has finally signed the final Christmas week agreement with the elves' union, and payslips go out on Friday.

Alberon worked out the details and agreed a first scenario with Juniper Quill, the union's delegate, then left you everything: "I had no time to write the other tests or touch the code and the union requested a written report. The first scenario is agreed, the rest is yours. Make sure the rules can be changed in just one place: these articles come back to the table every December."  
  
He also mentioned to keep track of and send any open questions to him and juniper because it's a time-sensitive matter.

**The actual requirement is simple:**

> Apply the two new articles of the [agreement](resources/union-agreement.md) in a week that includes Christmas Eve:
>
> - **Article 2, Christmas supplement:** the standard, night shift and peak season runs pay 0.50 more per paid hour,
> on the first 20 paid hours.
> - **Article 3, night rest:** the same runs refuse a night elf who is not on call and had less than 8 hours of rest.
>
> The agreement's meeting notes have the exact wording. Every other week is paid exactly as before.

## Your Task (40 minutes)

**Read** → **The supplement** → **The night rest** → **One place per article**

- The tests are green. A golden master records what the four runs pay in an ordinary week: the articles never touch it.
- Alberon's scenario proves Article 1 (on call), with its steps. The union reads the scenarios, never the code.
- How you word the scenarios and where each article lives in the code are yours to decide. Small steps, a commit each
time.
- **The trap:** each article touches three runs, and every December the union may change one. When it does, how many
places will you open, in the scenarios and in the code?

## Hints (if stuck)

<details class="orca-details">
<summary>Hint 1</summary>

Read Alberon's scenario aloud. Could Juniper tell which article it proves without opening the code? Write yours the same way.

</details>

<details class="orca-details">
<summary>Hint 2</summary>

A refusal is an outcome too. Between the step that runs the payroll and the step that checks the result, where does the refusal go?

</details>

<details class="orca-details">
<summary>Hint 3</summary>

Put the agreement next to the code. For each article, what decides whether it applies: the run, the elf or the week? Who should know it?

</details>

## How to play

1. **Open the code with your agent:** it will gladly write the Gherkin and the
 steps. Whether Juniper can read the result, and where each article ends up, is your call.
2. **Do the challenge** in 40 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** one scenario you are proud of and the place in the code where
 its article lives, and what you changed on the way.
4. **Compare** your scenarios with the other crafters'.

## Getting started

[Java](../../exercises/day16/java/README.md) · [C#](../../exercises/day16/csharp/README.md) · [Kotlin](../../exercises/day16/kotlin/README.md) · [TypeScript](../../exercises/day16/typescript/README.md) · [Python](../../exercises/day16/python/README.md) · [Rust](../../exercises/day16/rust/README.md) · [Scala](../../exercises/day16/scala/README.md)