# The board, for the night desk

Each section is one rule, with an example from a timeline. Times are UTC. A tile reads
`LEVEL@WHO`: `YELLOW@Ivy`, `RED@Ivy`, `RED@BELL`. DARK means no tile.

| Station | Warning pair window | Signature hold | Supplies |
|---|---|---|---|
| PUMPS | 90 s | 15 min | MILL |
| MILL | 90 s | 15 min | - |
| FOUNDRY | 90 s | 15 min | - |
| SLEIGH | 90 s | **5 min** | - |
| RESERVOIR | **180 s** | 15 min | PUMPS |

These values come from `stations.tsv`. The durations below come from `watchmaker.properties`.

## 1. The board repaints every 30 seconds

The board is redrawn at :00 and :30 of every minute, and stays as drawn until the next mark. A change at 23:41:05
shows up at 23:41:30. An event at exactly :00 or :30 is in that drawing.

## 2. Two warnings make a yellow

A WATCH alone shows nothing. A second WATCH on the same station within the pair window (90 s, reservoir 180 s,
counted inclusively) opens a yellow alarm. A pair is used up: the next yellow needs a fresh pair. A warning that
comes too late doesn't fail: it becomes the first of a new pair.

Example: mill warnings at 23:38:00 and 23:39:45 (105 s, too far apart): nothing. A third at 23:41:05 is 80 s
after the second: yellow at 23:41:05, on the board at 23:41:30.

A TRIP or a CLEAR on the station forgets a waiting warning.

## 3. TRIP turns it red

TRIP opens a red alarm, or turns the station's yellow alarm red. Turning yellow into red is a fresh start: an
earlier signature is gone and the red clock (section 6) starts at the TRIP. A TRIP on an alarm already red changes
nothing: its signature and its red clock stay.

## 4. Signing for an alarm (ACK)

ACK hides the station's open alarm for the station's hold: 15 minutes, **5 minutes for the sleigh**. The tile is
hidden up to and including the end of the hold, and back from the next drawing after it (section 1). The alarm is
still open: nothing was fixed.

- Signed at 22:14:00 (pumps): hidden until 22:29:00 included, back on the board at 22:29:30.
- Signed at 02:40:30 (sleigh): hidden until 02:45:30 included, back at 02:46:00.
- The last ACK counts. An ACK when the station has no open alarm does nothing (it doesn't wait for the next one).
- Signing a yellow doesn't cover the red it may turn into (section 3).

## 5. Who gets the tile: the clerk or the bell

SHIFT puts a clerk at the desk; OFF leaves it empty. Tiles carry the name of the clerk at the desk when the
board is drawn, whoever opened or signed the alarm.

With nobody at the desk, a red goes to the town bell (`RED@BELL`) and a yellow shows nothing.

## 6. A red nobody signs rings the bell after 10 minutes

A red that has **never been signed** for more than 10 minutes goes to the bell, even with a clerk at the desk.
The 10 minutes start at the TRIP that made it red. Exactly 10 minutes is not yet more.

Example: TRIP at 04:10:00, clerk at the desk, no ACK. 04:20:00: `RED@Opustelius`. 04:20:30: `RED@BELL`.
An ACK cancels the ten-minute escalation. When the hold ends, the tile returns to the clerk if someone
is at the desk. Otherwise it goes to the bell (section 5).

## 7. Work orders hide yellow, never red

WORK opens a 30-minute work order on a station (until 30 minutes later, that moment excluded); END closes it.
While it runs, the station's yellow is hidden. Red always shows: a TRIP during repairs is on the board, and with
an empty desk it rings the bell (section 5).

## 8. A red supplier hides its customer's yellow

```text
RESERVOIR ──supplies──▶ PUMPS ──supplies──▶ MILL
```

The reservoir supplies the pumps; the pumps supply the mill. While a supplier has an open red, its direct
customer's yellow is hidden. Only one step: a red reservoir doesn't hide the mill. Red always shows.

Example: pumps yellow at 21:01:30, then the reservoir trips at 21:04:00: the pumps tile goes dark.

## 9. CLEAR ends an alarm

CLEAR closes the station's alarm. The next WATCH pair or TRIP opens a new alarm, with no signature.

## 10. What a shift change does not do

SHIFT and OFF change only the name on the tile (section 5). Signatures, holds, the red clock and work orders
carry on as they were.

## 11. Strange but true

Rules that look like bugs. They are how the board works tonight: don't fix them, know them.

- An ACK before the alarm opens does nothing. It doesn't wait for the alarm.
- A second TRIP on a red keeps its signature and its red clock. A TRIP on a yellow drops both (section 3).
- Acknowledging a red alarm stops the ten-minute escalation. Once the hold ends, the bell still rings if the desk is empty.
- A signed red supplier still hides its customer's yellow.
- With nobody at the desk, a yellow shows nothing at all.
- The rota doesn't decide whose name is on the tile: the last SHIFT does.
- At the exact deadline: a warning pair still counts, an ACK still hides, a work order no longer hides, and
  the unsigned red has not reached the bell yet.

## Checking an incident

1. Which alarm is open on the station, and what level? (sections 2, 3, 9)
2. Is it signed, and is the hold over at the drawing time? (sections 1, 4)
3. Is a yellow hidden by a work order or a red supplier? (sections 7, 8)
4. Clerk, bell or nothing? (sections 5, 6)
5. Which drawing are you looking at? (section 1)

```mermaid
flowchart TD
    D["Drawing at the last :00 or :30"] --> O{"Open alarm on the station?"}
    O -- no --> DARK1["DARK"]
    O -- yes --> S{"Signed, hold not over?"}
    S -- yes --> DARK2["DARK"]
    S -- no --> L{"Level?"}
    L -- yellow --> H{"Work order running,<br/>or supplier red?"}
    H -- yes --> DARK3["DARK"]
    H -- no --> C{"Clerk at the desk?"}
    C -- yes --> YC["YELLOW@clerk"]
    C -- no --> DARK4["DARK"]
    L -- red --> B{"Desk empty, or red never signed<br/>for more than 10 min?"}
    B -- yes --> BELL["RED@BELL"]
    B -- no --> RC["RED@clerk"]
```

Not used by the board: the telegraph, the rota (the clerk is whoever signed in last), the bell peals and
the 1998 notebook converter.
