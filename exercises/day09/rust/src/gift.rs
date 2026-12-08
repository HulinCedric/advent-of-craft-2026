#[derive(Debug, Clone)]
pub struct Gift {
    id: String,
    name: String,
    weight_in_grams: i32,
    digital: bool,
}

impl Gift {
    pub fn new(id: &str, name: &str, weight_in_grams: i32, digital: bool) -> Gift {
        Gift {
            id: id.to_string(),
            name: name.to_string(),
            weight_in_grams: weight_in_grams,
            digital: digital,
        }
    }

    pub fn get_id(&self) -> String {
        self.id.clone()
    }

    pub fn set_id(&mut self, id: String) {
        self.id = id;
    }

    pub fn get_name(&self) -> String {
        self.name.clone()
    }

    pub fn set_name(&mut self, name: String) {
        self.name = name;
    }

    pub fn get_weight_in_grams(&self) -> i32 {
        self.weight_in_grams
    }

    pub fn set_weight_in_grams(&mut self, weight_in_grams: i32) {
        self.weight_in_grams = weight_in_grams;
    }

    pub fn is_digital(&self) -> bool {
        self.digital
    }

    pub fn set_digital(&mut self, digital: bool) {
        self.digital = digital;
    }
}

impl PartialEq for Gift {
    fn eq(&self, other: &Gift) -> bool {
        if self.weight_in_grams != other.weight_in_grams {
            return false;
        }
        if self.digital != other.digital {
            return false;
        }
        self.id == other.id && self.name == other.name
    }
}
