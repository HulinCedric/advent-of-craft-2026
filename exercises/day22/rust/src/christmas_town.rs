use crate::{NightResult, Optimizer, WaterNetwork, distribute};

pub struct ChristmasTown<O: Optimizer> {
    optimizer: O,
}

impl<O: Optimizer> ChristmasTown<O> {
    pub fn new(optimizer: O) -> Self {
        Self { optimizer }
    }

    pub fn night(&self, network: &WaterNetwork) -> NightResult {
        let proposals = self.optimizer.recommend(network);
        distribute(network.reservoir_litres, &proposals)
    }
}
