# Day 03: The Frost Golem

The goal isn't to finish. It's to predict the Golem's new size after each change. Every step below
comes with its size, so you can check your calls against it.

## Step 1: Count the starting points

Nesting multiplies: a break costs 1, plus 1 per level it sits in. Six lines count the neighbours. Here's what they
add to the Golem's size:

```java
for (int dy = -1; dy <= 1; dy++) {                          // 4
    for (int dx = -1; dx <= 1; dx++) {                      // 5
        if (dy != 0 || dx != 0) {                           // 6 + 1
            ...
            if (ny >= 0 && ny < frost.length) {             // 7 + 1
                if (nx >= 0 && nx < frost[ny].length) {     // 8 + 1
                    if (frost[ny][nx] == 'X') {             // 9
```

That's 42 of the 51. The other 9 are the two row loops, the crack `if`, its `else` and the last-row `if`.

*Why this step:* once you know where the 51 points come from, you can estimate how many your change will remove.

## Step 2: Extract the neighbour count

Select from `int cracks = 0;` to the end of the two neighbour loops and use Extract Method. Name it after what it
answers.

```java
} else {
    map.append((char) ('0' + cracksAround(frost, y, x)));
}
```

```java
private static int cracksAround(char[][] frost, int y, int x) {
    int cracks = 0;
    for (int dy = -1; dy <= 1; dy++) {
        for (int dx = -1; dx <= 1; dx++) {
            if (dy != 0 || dx != 0) {
                ...
```

**Size: 51 → 33.** `render` 9, `cracksAround` 24: still a frost shard.

*Why this step:* extracting the loops resets their nesting. Same loops, 18 fewer points. What size did you call?

## Step 3: One question, one name

Three nested `if`s ask two questions: is this neighbour on the map, and is it cracked? Give each one a method.

```java
if (dy != 0 || dx != 0) {
    if (isCracked(frost, y + dy, x + dx)) {
        cracks++;
    }
}
```

```java
private static boolean isCracked(char[][] frost, int y, int x) {
    return isOnTheMap(frost, y, x) && frost[y][x] == CRACK;
}

private static boolean isOnTheMap(char[][] frost, int y, int x) {
    return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
}
```

**Size: 33 → 22.** `cracksAround` 11, `isCracked` 1, `isOnTheMap` 1.

*Why this step:* a method name reveals the intention that three nested conditions hide. A cut you can't name is a bad
cut: it moves the complexity, it doesn't remove it.

⚠ **The edge of the Great Frost is not straight.** `frost[0].length` instead of `frost[y].length` reads as "it's a
grid". A test pins the different row lengths: that move cracks the Great Frost.

## Step 4: Eight neighbours, not nine cells

`dy` and `dx` walk nine cells, then an `if` drops the centre. A block has eight neighbours: say it in the code.

```java
private static final List<Step> NEIGHBOURS = List.of(
    new Step(-1, -1), new Step(-1, 0), new Step(-1, 1),
    new Step(0, -1), new Step(0, 1),
    new Step(1, -1), new Step(1, 0), new Step(1, 1));

private static long cracksAround(char[][] frost, int y, int x) {
    return NEIGHBOURS.stream()
        .filter(step -> isCracked(frost, y + step.dy(), x + step.dx()))
        .count();
}

private record Step(int dy, int dx) {
}
```

**Size: 22 → 11.** `cracksAround` 0. `render` is still at 9.

*Why this step:* the domain has neighbours, so the code gets a `NEIGHBOURS` object. Once it exists, the "is it me?"
check has nothing left to check.

- ⚠ **Unrolling the loops.** Nine flat `if`s, one per cell: no nesting left, and they cost 9. Breadth replaces
  depth.
- **Variation: extract the loop body.** Keep `for { for { … } }` and move the `if` into a method of its own: the loops
  cost 3. Fine if you prefer plain loops.
- Merging the centre check into one condition leaves `for { for { if } }`: 1 + 2 + 3 = 6, still a shard.

## Step 5: A guard clause for the block

The crack `if` and its `else` sit two loops deep in `render`. Extract the block and return early.

```java
for (int x = 0; x < frost[y].length; x++) {
    map.append(renderBlock(frost, y, x));
}
```

```java
private static String renderBlock(char[][] frost, int y, int x) {
    if (isCracked(frost, y, x)) {
        return String.valueOf(CRACK);
    }
    return String.valueOf(cracksAround(frost, y, x));
}
```

**Size: 11 → 8.** `render` 5, `renderBlock` 1. No frost shard left: the Golem is back to its normal size.

*Why this step:* an `else` always costs 1; a `return` costs nothing. A crack is just another question the code
already knows how to ask: `isCracked`.

## Going further

Got a few more minutes? Join the rows with `\n` and `render` no longer needs to check which one comes last.

```java
public static String render(char[][] frost) {
    return IntStream.range(0, frost.length)
        .mapToObj(y -> renderRow(frost, y))
        .collect(Collectors.joining("\n"));
}

private static String renderRow(char[][] frost, int y) {
    return IntStream.range(0, frost[y].length)
        .mapToObj(x -> renderBlock(frost, y, x))
        .collect(Collectors.joining());
}
```

**Size: 8 → 3.** `render` and `renderRow` 0.

*Why it pays off:* the map is rows joined by a line break, and now the code says exactly that. Size 3 isn't the
target; no shard is.

## You should end up with

```java
package xmastown.greatfrost;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * <p>The survey comes in one row per line: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
public class FrostMap {

    private static final char CRACK = 'X';

    private static final List<Step> NEIGHBOURS = List.of(
        new Step(-1, -1), new Step(-1, 0), new Step(-1, 1),
        new Step(0, -1), new Step(0, 1),
        new Step(1, -1), new Step(1, 0), new Step(1, 1));

    public static String render(char[][] frost) {
        return IntStream.range(0, frost.length)
            .mapToObj(y -> renderRow(frost, y))
            .collect(Collectors.joining("\n"));
    }

    private static String renderRow(char[][] frost, int y) {
        return IntStream.range(0, frost[y].length)
            .mapToObj(x -> renderBlock(frost, y, x))
            .collect(Collectors.joining());
    }

    private static String renderBlock(char[][] frost, int y, int x) {
        if (isCracked(frost, y, x)) {
            return String.valueOf(CRACK);
        }
        return String.valueOf(cracksAround(frost, y, x));
    }

    private static long cracksAround(char[][] frost, int y, int x) {
        return NEIGHBOURS.stream()
            .filter(step -> isCracked(frost, y + step.dy(), x + step.dx()))
            .count();
    }

    private static boolean isCracked(char[][] frost, int y, int x) {
        return isOnTheMap(frost, y, x) && frost[y][x] == CRACK;
    }

    private static boolean isOnTheMap(char[][] frost, int y, int x) {
        return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
    }

    private record Step(int dy, int dx) {
    }
}
```

The code, in every stack: [Java](../../solutions/day03/java) · [C#](../../solutions/day03/csharp) · [Kotlin](../../solutions/day03/kotlin) ·
[TypeScript](../../solutions/day03/typescript) · [Python](../../solutions/day03/python).

## Share your experience

- Which call surprised you the most, and what did you think the move would do?
- Was there a method you couldn't name? What did you do with it?
- How did the lives change the way you played?

## Recap

**What to remember:**

1. Nesting multiplies. Extract the deepest part first: the same lines cost less once they have a name.
2. Reveal intentions with methods. Each method answers one question you can name: "is it on the map?", "is it
   cracked?", "how many cracks around?".
3. Make the objects that make sense for the domain explicit. A block has eight neighbours: once `NEIGHBOURS` exists,
   the loops and the "is it me?" check go away.
4. Make the change, then give `play` your prediction.
