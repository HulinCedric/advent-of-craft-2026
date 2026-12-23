use std::collections::HashMap;

use crate::Consumer;

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct NightResult {
    deliveries: HashMap<Consumer, u32>,
    pub remaining_litres: u32,
}

impl NightResult {
    pub fn new(deliveries: HashMap<Consumer, u32>, remaining_litres: u32) -> Self {
        Self {
            deliveries,
            remaining_litres,
        }
    }

    pub fn delivered(&self, consumer: Consumer) -> u32 {
        self.deliveries.get(&consumer).copied().unwrap_or(0)
    }

    pub fn total_delivered(&self) -> u32 {
        self.deliveries.values().sum()
    }
}
