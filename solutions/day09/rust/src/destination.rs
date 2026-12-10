#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Destination {
    city: String,
    distance_km: i32,
    crosses_sea: bool,
    crosses_ocean: bool,
}

impl Destination {
    pub const NEAR_FOR_DELIVERIES_LIMIT_KM: i32 = 500;

    pub fn new(city: &str, distance_km: i32, crosses_sea: bool, crosses_ocean: bool) -> Self {
        Self { city: city.to_string(), distance_km, crosses_sea, crosses_ocean }
    }

    pub fn city(&self) -> &str {
        &self.city
    }

    pub fn distance_km(&self) -> i32 {
        self.distance_km
    }

    pub fn crosses_sea(&self) -> bool {
        self.crosses_sea
    }

    pub fn crosses_ocean(&self) -> bool {
        self.crosses_ocean
    }

    pub fn is_near_for_deliveries(&self) -> bool {
        self.distance_km <= Self::NEAR_FOR_DELIVERIES_LIMIT_KM
    }

    pub fn crosses_water(&self) -> bool {
        self.crosses_sea || self.crosses_ocean
    }

    pub fn is_near(&self) -> bool {
        self.distance_km < 500
    }
}
