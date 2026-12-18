# Watchmaker logbook

Three questions Alberon never got to the bottom of:

- The pump house was signed for at 03:14. At 03:30 it was back on the board. Did the pump stop twice?
- The reservoir float sent two warnings two and a half minutes apart and the tile went yellow.
  At the mill, the same gap shows nothing.
- The pump house was yellow. A few minutes later its tile went dark on its own, and nobody had touched it.

They are in `leads.txt`. Replay them from the Kotlin project root after `./gradlew installDist`:

```sh
build/install/watchmaker/bin/watchmaker watchmaker/leads.txt
build/install/watchmaker/bin/watchmaker "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:30:00"
build/install/watchmaker/bin/watchmaker --ledger "2026-12-01 | PUMPS | 03:10:00 SHIFT Ivy, 03:12:30 TRIP PUMPS, 03:14:00 ACK PUMPS | 03:30:00"
```

A report has four fields separated by pipes: the date, the station whose tile you look at, a comma-separated
timeline and the time you look at the board. Each replay starts with an empty board, no work orders and nobody
at the desk. Times are UTC, 24-hour with seconds, in order. Events stamped at the observation time have happened.
`--ledger` adds the incident book behind the board.

- Stations: PUMPS, MILL, FOUNDRY, SLEIGH, RESERVOIR.
- Sensor messages: WATCH (a warning), TRIP and CLEAR, each with a station.
- At the desk: ACK signs for a station's alarm. SHIFT takes a clerk's name (Ivy). OFF leaves the desk empty.
- Maintenance: WORK opens a work order on a station, END closes it.
- The board shows DARK, or a tile such as YELLOW@Ivy, RED@Ivy or RED@BELL.
