use crate::{AllocationProposal, WaterNetwork};

pub trait Optimizer {
    fn recommend(&self, network: &WaterNetwork) -> Vec<AllocationProposal>;
}
