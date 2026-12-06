/// A workshop's signed stock adjustment: units produced (> 0) or returned (< 0).
pub struct Adjustment {
    pub workshop: String,
    pub units: i32,
}

impl Adjustment {
    pub fn new(workshop: &str, units: i32) -> Self {
        Self { workshop: workshop.to_string(), units }
    }
}
