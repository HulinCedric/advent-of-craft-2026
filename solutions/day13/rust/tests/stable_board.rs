mod common;

use common::{FixedClock, now, reindeer};
use sleigh_team::fitness::ReindeerFitness;
use sleigh_team::stable_board::StableBoard;

#[test]
fn shows_who_is_ready_and_who_is_grounded() {
    let board = StableBoard::new(ReindeerFitness::new(FixedClock(now())), FixedClock(now()));
    let stable = [reindeer("Dasher", true, vec![]), reindeer("Comet", false, vec![])];

    assert_eq!(
        board.print(&stable),
        "Stable board, 2026-12-13 18:00\n\
         Dasher   READY\n\
         Comet    GROUNDED\n"
    );
}
