use crate::Consumer;

/// What a consumer's meter recorded last night, in litres.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct Reading {
    pub consumer: Consumer,
    pub litres: u32,
}

impl Reading {
    pub fn new(consumer: Consumer, litres: u32) -> Self {
        Self { consumer, litres }
    }
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct WaterNetwork {
    pub reservoir_litres: u32,
    pub readings: Vec<Reading>,
}

impl WaterNetwork {
    pub fn new(reservoir_litres: u32, readings: Vec<Reading>) -> Self {
        Self {
            reservoir_litres,
            readings,
        }
    }

    pub fn last_night(&self, consumer: Consumer) -> u32 {
        self.readings
            .iter()
            .filter(|reading| reading.consumer == consumer)
            .map(|reading| reading.litres)
            .sum()
    }
}
