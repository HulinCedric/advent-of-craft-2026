# Day 17: The Night Shift

You haven't changed a single line of code tonight. But can you explain why the pump alarm you acknowledged
at 03:14 is back on the board at 03:30?

Your agent can read through the Watchmaker in seconds. Understanding what it does is another matter.

## Before anything: what a section looks like

Opustelius has only your documentation to work out when the alarm will come back.
**Give each rule its own section. Include the numbers, what happens at the boundary and an example.** Here's one:

```markdown
## Acknowledging an alarm (ACK)

ACK hides an open alarm for 15 minutes (5 minutes for the sleigh).
The tile is still hidden at the exact moment the hold ends. It reappears the next time the board refreshes.

- Pumps: acknowledged at 22:14:00, still hidden at 22:29:00, back on the board at 22:29:30.
```

Knowing that `Alarm.sign` records a signature doesn't tell Opustelius when the alarm will come back.

## 1. Replay the same events one second apart

Start with Alberon's three questions. For the pumps, keep the events exactly as they are and move the
observation time forward by one second. What do you expect to see?

```sh
java -cp target/classes town.Replay "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:29:29"
# 2026-12-01  PUMPS  DARK
java -cp target/classes town.Replay "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:29:30"
# 2026-12-01  PUMPS  RED@Ivy
```

That one-second difference reveals two rules. At 03:29:00, exactly 15 minutes after the ACK, the alarm is
still hidden. The board refreshes only at :00 and :30, so the alarm first reappears at 03:29:30.
Add `--ledger` to see what the incident book says about the pump.

*Why:* a rule you haven't checked with a replay is only a guess.

## 2. Read the data before the classes

Most of the numbers live in `stations.tsv` and `watchmaker.properties`, not in the code:

```text
# station    intake  hold  feeds  code  peal   revised
SLEIGH       90      300   -      SL    .-.-   2009
RESERVOIR    180     -     PUMPS  RE    --     1998
```

If you'd stopped at `Signature.STANDARD_HOLD`, you'd have documented a 15-minute hold for every station.
You'd also have been wrong about the sleigh. Its hold is 300 seconds, just 5 minutes.
The reservoir has an exception too: it pairs warnings up to 180 seconds apart instead of 90.

## 3. Use the agent to understand and challenge the rules

It's tempting to ask your agent to document the entire Watchmaker. It'll probably do a decent job, too.

Now close the documentation. Can you explain when the pump alarm will come back?

If you're unsure, try asking your agent for a counterexample:

> Explain each rule that affects the board in two lines. Include the numbers and the boundary conditions.
> Then challenge my explanation. Give me a sequence of events where I'd predict the wrong tile.
> Ask me at most two questions at a time.

Write each rule in your own words, then check it with a replay (step 1).

**Write down the surprises too.** Here's what that looks like in the handover:

```markdown
## Strange but true

- An ACK before the alarm opens does nothing. It doesn't wait for the alarm.
- Acknowledging a red alarm stops the ten-minute escalation. Once the hold ends, the bell still rings if the desk is empty.
- A signed red supplier still hides its customer's yellow.
- With nobody at the desk, a yellow shows nothing at all.
```

*Warning:* the agent will happily document every class. The telegraph, the rota, the bell peals and the
notebook converter never change the board. Leave them out.

## 4. Follow one tile through the code

To see how the Watchmaker decides what to display, follow `ControlRoom` → `Painter` → `Board`.
In `Board.paint`, look at which alarms get filtered out and how `recipient` picks a name. That's where
`Suppression` and `BellTower` come in:

```java
List<Tile> paint(Instant at) {
    return book.open().stream()
            .filter(alarm -> !alarm.isSigned(at))
            .filter(alarm -> !suppression.hides(alarm, at))
            .sorted(Comparator.comparing(Alarm::openedAt))
            .flatMap(alarm -> recipient(alarm, at)
                    .map(name -> new Tile(alarm.station(), alarm.level(), name)).stream())
            .toList();
}
```

At three in the morning, would you rather read five paragraphs or follow a diagram?

```mermaid
flowchart TD
    O{"Open alarm?"} -- no --> DARK1["DARK"]
    O -- yes --> S{"Signed, hold not over?"}
    S -- yes --> DARK2["DARK"]
    S -- no --> L{"Level?"}
    L -- yellow --> H{"Work order or red supplier?"}
    H -- yes --> DARK3["DARK"]
    H -- no --> C{"Clerk at the desk?"}
    C -- yes --> YC["YELLOW@clerk"]
    C -- no --> DARK4["DARK"]
    L -- red --> B{"Desk empty, or red for over 10 min without an ACK?"}
    B -- yes --> BELL["RED@BELL"]
    B -- no --> RC["RED@clerk"]
```

Try following the red branch twice after the hold ends: once with Ivy at the desk and once with the desk empty.
Can Opustelius find both answers in your documentation?

## 5. At night: point, check, write it down

For each report, point Opustelius to one section, or two when one rule isn't enough.
You may find yourself explaining something you thought you'd already documented.

What was missing? An example? A boundary condition? A heading he could actually find?

Replay the events to check your answer, then update the documentation. The next elf on duty won't have
access to your conversation.

*Variation:* a "predict a tile" table at the top, each row pointing to a section, makes a good index.

## You should end up with

A handover with about ten sections, one per rule, plus the surprises and a decision diagram.
Compare yours with the reference for your stack:
[Java](../../solutions/day17/java/documentation/README.md) · [C#](../../solutions/day17/csharp/documentation/README.md) ·
[Kotlin](../../solutions/day17/kotlin/documentation/README.md) · [TypeScript](../../solutions/day17/typescript/documentation/README.md) ·
[Python](../../solutions/day17/python/documentation/README.md)

## Share your experience

- Which report made you change a rule you thought you knew?
- Which rule looked like a bug to you? Did you write it down?
- By dawn, which part of your handover had helped Opustelius the most?

## Recap

You can assume the AI was used well if:

- you can explain each rule in your own words, and your agent tried to find counterexamples;
- each section states a rule, its numbers and its boundary, not a class;
- the strange rules are written down, not fixed;
- the numbers from `stations.tsv` and `watchmaker.properties` are in the documentation;
- a diagram or table shows how the Watchmaker decides what to display;
- what you explained at night ended up in the documentation.

### What to remember

- Good documentation helps someone answer a question without having to read the code.
- Include the numbers, the boundary conditions and an example. That's often where misunderstandings hide.
- Use your agent to challenge your understanding. If you can't explain a rule yourself, keep digging.
- Document surprising behaviour too. Someone will eventually run into it.
