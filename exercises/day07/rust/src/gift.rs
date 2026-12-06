pub struct Gift {
    pub name: String,
    pub kg: f64,
}

impl Gift {
    pub fn new(name: &str, kg: f64) -> Self {
        Gift { name: name.to_string(), kg }
    }
}
