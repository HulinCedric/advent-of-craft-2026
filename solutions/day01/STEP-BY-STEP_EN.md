# Day 1: The Gift Allocator That Kept Breaking

The allocator works. You want to make it easier to read. If Timmy goes home with one fewer gift, how will you know?

The examples below use Java.

## First, give the test something to check

The approval test is already wired up, but the report is empty. Start with two lines. For each child, record their
name, age, whether they're on the nice list, and how many gifts they get.

```java
    private String line(String name, int age, boolean nice) {
        return String.format("%s,%d,%s -> %d\n", name, age, nice, allocator.allocate(name, age, nice));
    }
```

```
Carol,20,false -> 1
Alice,20,true -> 3
```

**A green test with an empty report proves nothing.** And in Alberon's report, all three kids are 20. What happens with someone younger?

## Step 1: Read what the code does, not what its comments say

```java
        // kids under 18 get a safety toy
        if (age < 13) {
            gifts += 1;
        }

        // special handling
        if (childName.equals("Timmy")) {
            gifts = gifts * 2;
        }

        // temporary: remove after the holiday season
        if (nice && age < 10) {
            gifts += 1;
        }
```

Say Carol is 13 and isn't on the nice list. The comment promises her a safety toy. Follow the code by hand, though,
and she gets just one gift. “Fix” the cutoff to match the comment and she'll get two.

Now try Timmy, age 8, on the nice list. He has four gifts by the time the allocator doubles his share.
That “temporary” rule adds one more, bringing him to nine.

## Step 2: Pin the behavior

Add a line for each case. Run the test against the original code and read the `*.received.txt` file before you approve it:

```java
        report.append(line("Carol", 20, false));        // base: naughty adult
        report.append(line("Alice", 20, true));         // nice: +2
        report.append(line("Carol", 12, false));        // under 13: +1
        report.append(line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.append(line("Timmy", 20, false));        // Timmy: doubled
        report.append(line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.append(line("Emma", 8, true));           // nice and under 10: +1
        report.append(line("Emma", 12, true));          // ...and nice at 12
        report.append("TOTAL|").append(GiftAllocator.getTotalGifts()).append("\n");
```

```
Carol,20,false -> 1
Alice,20,true -> 3
Carol,12,false -> 2
Carol,13,false -> 1
Timmy,20,false -> 2
Timmy,8,true -> 9
Emma,8,true -> 5
Emma,12,true -> 4
TOTAL|27
```

Once you've approved the report, run the test again. It should pass. Now you have a record of what each child got.

- **Variation:** with `CombinationApprovals`, you can try a few names at every age from 0 to 20, on and off the nice
  list. It's a longer report to read, but you don't have to guess which ages matter.
- ⚠ **If you split the cases into separate tests,** `totalGifts` keeps counting from one test to the next. Running
  a test on its own can give you a different total. Keep one test, leave out the `TOTAL` line, or record how much
  the counter went up during each test.

## Step 3: Break it on purpose

Try these changes one at a time. Run the test after each change, then undo it:

- change `13` to `18`;
- double Timmy's share after the last bonus instead of before it;
- delete the "temporary" rule.

The test should fail each time. For instance, when you change `13` to `18`, look at Carol's line:

```
Carol,13,false -> 2   (approved: 1)
```

If the test stays green, undo the change first. Add the missing case and approve its result **against the original
code**. Make the same change again: this time the test should fail. Undo it before moving on.

Why wouldn't coverage catch this? With Carol at 12 and Alice at 20, you've already tried both sides of the cutoff.
But moving it from `13` to `18` doesn't change either child's gifts. It's Carol at 13 who gives the change away.

## Step 4: Refactor

**From here on, the approved file doesn't change.** If the test goes red, undo your last change.

Give the age cutoffs and “Timmy” names of their own. We know why Timmy gets double: he's the mayor's kid.
Why 13? We don't know. That's worth saying in the comment.

```java
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private static final int SAFETY_TOY_MAX_AGE = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private static final String MAYORS_KID = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private static final int LITTLE_NICE_MAX_AGE = 10;
```

Keep the under-10 nice-list bonus *after* the doubling. Swap them and Timmy goes home with ten gifts instead of nine.

```java
        // Order matters: the mayor's kid is doubled BEFORE the little-nice bonus.
        if (childName.equals(MAYORS_KID)) {
            gifts *= 2;
        }
```

- **Variation:** put the rules in an `applyPolicy` method that works out each child's share. Then `allocate` can
  add that share to the running total.

## Going further

Come on, we've still got 5 minutes ahead of us! One comment is still asking you to take it on trust: “Order
matters”. And a comment is what lied to you in the first place.

Give each rule a name and write the whole thing as one formula. The parentheses now do the comment's job: Timmy is
doubled before the little-nice bonus.

```java
    public int allocate(String childName, int age, boolean nice) {
        int gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age))
                * mayorsKidFactor(childName)
                + littleNiceBonus(nice, age);

        totalGifts += gifts;
        return gifts;
    }
```

Run the test after each extraction: the approved file still doesn't change. Move `littleNiceBonus` inside the
parentheses and the test goes red: Timmy, 8, gets 10.

## One way to put it together

```java
package com.christmastown.gifts;

public class GiftAllocator {

    // The mayor's office reads this for the annual report. Do not remove.
    private static int totalGifts = 0;

    private static final int BASE_GIFT = 1;
    // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
    private static final int SAFETY_TOY_MAX_AGE = 13;
    // The mayor's kid gets double (see the brief). Don't touch it.
    private static final String MAYORS_KID = "Timmy";
    // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
    private static final int LITTLE_NICE_MAX_AGE = 10;

    public int allocate(String childName, int age, boolean nice) {
        int gifts = (BASE_GIFT + niceBonus(nice) + safetyToy(age))
                * mayorsKidFactor(childName)
                + littleNiceBonus(nice, age);

        totalGifts += gifts;
        return gifts;
    }

    private static int niceBonus(boolean nice) {
        return nice ? 2 : 0;
    }

    private static int safetyToy(int age) {
        return age < SAFETY_TOY_MAX_AGE ? 1 : 0;
    }

    private static int mayorsKidFactor(String childName) {
        return childName.equals(MAYORS_KID) ? 2 : 1;
    }

    private static int littleNiceBonus(boolean nice, int age) {
        return nice && age < LITTLE_NICE_MAX_AGE ? 1 : 0;
    }

    public static int getTotalGifts() {
        return totalGifts;
    }
}
```

```java
package com.christmastown.gifts;

import org.approvaltests.Approvals;
import org.junit.jupiter.api.Test;

/**
 * Approval test: the allocator's behavior must match the approved baseline
 * (GiftAllocatorApprovalTest.allocationMatchesApprovedBaseline.approved.txt, next to this file).
 *
 * The baseline was captured from the LEGACY code before the refactor. If this
 * test fails, you changed behavior, even if the change "looks like a fix."
 */
class GiftAllocatorApprovalTest {

    private final GiftAllocator allocator = new GiftAllocator();

    @Test
    void allocationMatchesApprovedBaseline() {
        StringBuilder report = new StringBuilder();

        report.append(line("Carol", 20, false));        // base: naughty adult
        report.append(line("Alice", 20, true));         // nice: +2
        report.append(line("Carol", 12, false));        // under 13: +1
        report.append(line("Carol", 13, false));        // 13: no bonus (the comment says 18)
        report.append(line("Timmy", 20, false));        // Timmy: doubled
        report.append(line("Timmy", 8, true));          // doubled BEFORE the little-nice bonus
        report.append(line("Emma", 8, true));           // nice and under 10: +1
        report.append(line("Emma", 12, true));          // ...and nice at 12
        report.append("TOTAL|").append(GiftAllocator.getTotalGifts()).append("\n");

        Approvals.verify(report.toString());
    }

    private String line(String name, int age, boolean nice) {
        return String.format("%s,%d,%s -> %d\n", name, age, nice, allocator.allocate(name, age, nice));
    }
}
```

## Share your experience

- Which gift count surprised you?
- Could you change a rule and still get a green test? Which one?

## Recap

Before refactoring, record what each child gets, even when the comment promises something else. Then change a rule
on purpose: when the test fails for the child you expected, you know what it's protecting.
