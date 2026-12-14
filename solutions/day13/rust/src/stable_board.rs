use crate::clock::Clock;
use crate::fitness::ReindeerFitness;
use crate::model::Reindeer;

pub struct StableBoard<F: Clock, C: Clock> {
    fitness: ReindeerFitness<F>,
    clock: C,
}

impl<F: Clock, C: Clock> StableBoard<F, C> {
    pub fn new(fitness: ReindeerFitness<F>, clock: C) -> Self {
        Self { fitness, clock }
    }

    pub fn print(&self, stable: &[Reindeer]) -> String {
        let mut board = format!("Stable board, {}\n", self.clock.now().format("%Y-%m-%d %H:%M"));
        for reindeer in stable {
            let status = if self.fitness.can_fly(reindeer) { "READY" } else { "GROUNDED" };
            board.push_str(&format!("{:<8} {}\n", reindeer.name, status));
        }
        board
    }
}
