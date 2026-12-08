#[derive(Debug, Clone)]
pub struct Destination {
    city: String,
    distance_km: i32,
    crosses_sea: bool,
    crosses_ocean: bool,
}

impl Destination {
    pub fn new(city: &str, distance_km: i32, crosses_sea: bool, crosses_ocean: bool) -> Destination {
        Destination {
            city: city.to_string(),
            distance_km: distance_km,
            crosses_sea: crosses_sea,
            crosses_ocean: crosses_ocean,
        }
    }

    pub fn get_city(&self) -> String {
        self.city.clone()
    }

    pub fn set_city(&mut self, city: String) {
        self.city = city;
    }

    pub fn get_distance_km(&self) -> i32 {
        self.distance_km
    }

    pub fn set_distance_km(&mut self, distance_km: i32) {
        self.distance_km = distance_km;
    }

    pub fn is_crosses_sea(&self) -> bool {
        self.crosses_sea
    }

    pub fn set_crosses_sea(&mut self, crosses_sea: bool) {
        self.crosses_sea = crosses_sea;
    }

    pub fn is_crosses_ocean(&self) -> bool {
        self.crosses_ocean
    }

    pub fn set_crosses_ocean(&mut self, crosses_ocean: bool) {
        self.crosses_ocean = crosses_ocean;
    }

    pub fn is_near(&self) -> bool {
        self.distance_km < 500
    }
}

impl PartialEq for Destination {
    fn eq(&self, other: &Destination) -> bool {
        if self.distance_km != other.distance_km {
            return false;
        }
        if self.crosses_sea != other.crosses_sea || self.crosses_ocean != other.crosses_ocean {
            return false;
        }
        self.city == other.city
    }
}
