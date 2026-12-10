#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Gift {
    id: String,
    name: String,
    weight_in_grams: i32,
    is_digital: bool,
}

impl Gift {
    pub const CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS: i32 = 30_000;
    pub const DRONE_WEIGHT_LIMIT_IN_GRAMS: i32 = 1_000;

    pub fn new(id: &str, name: &str, weight_in_grams: i32, is_digital: bool) -> Self {
        Self { id: id.to_string(), name: name.to_string(), weight_in_grams, is_digital }
    }

    pub fn id(&self) -> &str {
        &self.id
    }

    pub fn name(&self) -> &str {
        &self.name
    }

    pub fn weight_in_grams(&self) -> i32 {
        self.weight_in_grams
    }

    pub fn is_digital(&self) -> bool {
        self.is_digital
    }

    pub fn fits_a_classic_sleigh(&self) -> bool {
        self.weight_in_grams <= Self::CLASSIC_SLEIGH_WEIGHT_LIMIT_IN_GRAMS
    }

    pub fn fits_a_drone(&self) -> bool {
        !self.is_digital && self.weight_in_grams < Self::DRONE_WEIGHT_LIMIT_IN_GRAMS
    }
}
