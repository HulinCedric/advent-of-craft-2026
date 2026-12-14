use crate::clock::Clock;
use crate::fitness::ReindeerFitness;
use crate::model::Reindeer;

pub const TEAM_SIZE: usize = 9;

pub struct TeamPlanner<C: Clock> {
    fitness: ReindeerFitness<C>,
}

impl<C: Clock> TeamPlanner<C> {
    pub fn new(fitness: ReindeerFitness<C>) -> Self {
        Self { fitness }
    }

    pub fn harness(&self, stable: &[Reindeer]) -> Result<Vec<Reindeer>, String> {
        let team: Vec<Reindeer> = stable
            .iter()
            .filter(|reindeer| self.fitness.can_fly(reindeer))
            .take(TEAM_SIZE)
            .cloned()
            .collect();
        if team.len() < TEAM_SIZE {
            return Err(format!("Not enough reindeer to harness: {} of {}", team.len(), TEAM_SIZE));
        }
        Ok(team)
    }
}
