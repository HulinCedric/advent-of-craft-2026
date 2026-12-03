![Measure the impact of a remote call on water network monitoring](img/card-en.webp)

# Day 04: Measure the impact of a remote call on water network monitoring

## The scenario

The Christmas Town water network produces a health report for its pumping stations.
The report gives the right values.
Yet processing performance decreases as the number of stations grows.
Should a remote request be repeated for every station?

**The requirement is simple:**
> Measure the current performance and improve it without breaking the behavior.

## Your task (30 minutes)

1. Run the tests, then measure the baseline at 10, 100 and 1,000 stations.
2. Record the median duration, single calls and batch calls.
3. Identify the defect that makes repository access grow.
4. Fix the code, repeat the same measurements and verify that pressure, dates and stations remain unchanged.
5. A faster duration is not enough.
Check the counters too: after the fix, no measurement should be loaded one station at a time.
A faster measurement can still hide a defect if it leaves repeated calls in place.

## Files

| Element | What it is | Question to ask |
|---|---|---|
| The health report service | Builds the report from the stations | How many times does it query the repository for N stations? |
| The fake repository | Simulates remote measurements and counts calls | Which operation can replace the loop of single calls? |
| The reference measurement tool | Computes a median over ten runs | What trend appears between 10, 100 and 1,000 stations? |
| The optional benchmark | Compares several volumes with the stack benchmark | Is duration alone enough to prove the fix? |

## How to play

1. **Open the code with or without your agent:** your call. If you use an agent, ask it to measure before changing
   anything, and read the counters yourself.
2. **Do the challenge** in 30 minutes.
3. **Post on [Discord](https://discord.gg/qEVTkqD4E)** your before and after measurements (median and counters), and
   what you take away from them.
4. **Compare** your measurements with the other crafters'.

## Getting started

Follow the prerequisites and exact commands in [the C# guide](../../exercises/day04/csharp/README.md), [the Java guide](../../exercises/day04/java/README.md), [the Kotlin guide](../../exercises/day04/kotlin/README.md), [the TypeScript guide](../../exercises/day04/typescript/README.md) or [the Python guide](../../exercises/day04/python/README.md).

<details><summary>Hint 1: where does the problem start?</summary>

Count the calls around the operation that loads one station's measurement.
How many are made for a 1,000-station report?

</details>

<details><summary>Hint 2: which operation replaces the loop?</summary>

Look for a grouped operation in the repository interface.
It accepts the identifiers of all stations and returns the available measurements in one access.

</details>

## Validation criteria

The fix is validated only if all of these conditions are true:

- the tests pass;
- `Single measurement calls` equals `0`;
- `Batch measurement calls` equals `1`;
- `GetAllCalls` equals `1`;
- the same functional data is produced before and after.
