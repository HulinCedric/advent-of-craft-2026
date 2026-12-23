//! Winter nights in Christmas Town, the same ones every run and in every language of this exercise.

use crate::{Consumer, Reading, WaterNetwork};

pub const WINTER_SEED: u64 = 2212;

pub fn tonight() -> WaterNetwork {
    WaterNetwork::new(
        10_000,
        vec![
            Reading::new(Consumer::Homes, 1_500),
            Reading::new(Consumer::Repairs, 900),
            Reading::new(Consumer::Factory, 1_300),
            Reading::new(Consumer::AiCooling, 2_500),
        ],
    )
}

pub struct Nights {
    random: JavaRandom,
}

impl Nights {
    pub fn new(seed: u64) -> Self {
        Self {
            random: JavaRandom::new(seed),
        }
    }

    pub fn next_night(&mut self) -> WaterNetwork {
        let reservoir = self.between(500, 14_000);
        let homes = self.between(400, 2_200);
        let repairs = self.between(100, 1_200);
        let factory = self.between(300, 2_500);
        let cooling = self.between(500, 3_000);
        WaterNetwork::new(
            reservoir,
            vec![
                Reading::new(Consumer::Homes, homes),
                Reading::new(Consumer::Repairs, repairs),
                Reading::new(Consumer::Factory, factory),
                Reading::new(Consumer::AiCooling, cooling),
            ],
        )
    }

    fn between(&mut self, min: u32, max: u32) -> u32 {
        min + self.random.next_int(max - min + 1)
    }
}

const MULTIPLIER: u64 = 0x5_DEEC_E66D;
const MASK: u64 = (1 << 48) - 1;

/// Same sequence as java.util.Random, so that every stack simulates the same winter.
struct JavaRandom {
    state: u64,
}

impl JavaRandom {
    fn new(seed: u64) -> Self {
        Self {
            state: (seed ^ MULTIPLIER) & MASK,
        }
    }

    fn next_int(&mut self, bound: u32) -> u32 {
        if bound.is_power_of_two() {
            return ((u64::from(bound) * u64::from(self.next_bits())) >> 31) as u32;
        }
        loop {
            let bits = self.next_bits();
            let value = bits % bound;
            if i64::from(bits) - i64::from(value) + i64::from(bound - 1) <= i64::from(i32::MAX) {
                return value;
            }
        }
    }

    fn next_bits(&mut self) -> u32 {
        self.state = self.state.wrapping_mul(MULTIPLIER).wrapping_add(0xB) & MASK;
        (self.state >> 17) as u32
    }
}
