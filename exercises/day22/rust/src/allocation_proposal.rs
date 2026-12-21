use crate::{Consumer, Priority};

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct AllocationProposal {
    pub consumer: Consumer,
    pub requested_litres: u32,
    pub priority: Priority,
}

impl AllocationProposal {
    pub fn new(consumer: Consumer, requested_litres: u32, priority: Priority) -> Self {
        Self {
            consumer,
            requested_litres,
            priority,
        }
    }
}
