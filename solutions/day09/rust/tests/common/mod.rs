#![allow(dead_code)]

use delivery_service::{Destination, Gift};

pub struct GiftBuilder {
    is_digital: bool,
    weight_in_grams: i32,
}

impl GiftBuilder {
    pub fn weighing(mut self, grams: i32) -> Self {
        self.weight_in_grams = grams;
        self
    }

    pub fn build(self) -> Gift {
        Gift::new("G001", "Gift", self.weight_in_grams, self.is_digital)
    }
}

pub struct DestinationBuilder {
    distance_km: i32,
    crosses_sea: bool,
    crosses_ocean: bool,
}

impl DestinationBuilder {
    pub fn at(mut self, distance_km: i32) -> Self {
        self.distance_km = distance_km;
        self
    }

    pub fn across_the_sea(mut self) -> Self {
        self.crosses_sea = true;
        self
    }

    pub fn across_the_ocean(mut self) -> Self {
        self.crosses_ocean = true;
        self
    }

    pub fn build(self) -> Destination {
        Destination::new("City", self.distance_km, self.crosses_sea, self.crosses_ocean)
    }
}

pub fn a_parcel() -> GiftBuilder {
    GiftBuilder { is_digital: false, weight_in_grams: 1200 }
}

pub fn a_digital_gift() -> GiftBuilder {
    GiftBuilder { is_digital: true, weight_in_grams: 1200 }
}

pub fn a_destination() -> DestinationBuilder {
    DestinationBuilder { distance_km: 120, crosses_sea: false, crosses_ocean: false }
}
