#[derive(Debug, Clone, Copy, PartialEq, Eq, Hash, PartialOrd, Ord)]
pub enum Consumer {
    Homes,
    Repairs,
    Factory,
    AiCooling,
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Need {
    Essential,
    Discretionary,
}

impl Consumer {
    pub const ALL: [Consumer; 4] = [
        Consumer::Homes,
        Consumer::Repairs,
        Consumer::Factory,
        Consumer::AiCooling,
    ];

    pub fn label(self) -> &'static str {
        match self {
            Consumer::Homes => "Homes",
            Consumer::Repairs => "Repair workshop",
            Consumer::Factory => "Toy factory",
            Consumer::AiCooling => "AI cooling",
        }
    }

    pub fn need(self) -> Need {
        match self {
            Consumer::Homes | Consumer::Repairs => Need::Essential,
            Consumer::Factory | Consumer::AiCooling => Need::Discretionary,
        }
    }
}
