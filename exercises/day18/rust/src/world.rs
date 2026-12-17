// The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
// Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
use std::collections::HashMap;

pub const SEED: u32 = 20261224;
pub const HOUSES: usize = 200_000;

const CITIES: [&str; 10] = [
    "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork",
];

const STREETS: [&str; 40] = [
    "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
    "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
    "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
    "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
    "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
    "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close",
];

const FLUES: [&str; 3] = ["A", "B", "C"];

#[derive(Clone, Debug, PartialEq, Eq)]
pub struct ChimneyRow {
    pub id: i64,
    pub address: String,
    pub flue: String,
    pub status: String,
    pub surveyed_in: i64,
}

#[derive(Clone, Debug)]
pub struct RoofStop {
    pub route: String,
    pub seq: i64,
    pub address: String,
    pub flue: String,
}

pub struct World {
    pub chimneys: Vec<ChimneyRow>,
    pub stops: Vec<RoofStop>,
}

// mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
struct Mulberry32(u32);

impl Mulberry32 {
    fn next(&mut self) -> f64 {
        self.0 = self.0.wrapping_add(0x6d2b79f5);
        let mut t = self.0;
        t = (t ^ (t >> 15)).wrapping_mul(t | 1);
        t ^= t.wrapping_add((t ^ (t >> 7)).wrapping_mul(t | 61));
        (t ^ (t >> 14)) as f64 / 4294967296.0
    }
}

pub fn build_world() -> World {
    let mut random = Mulberry32(SEED);
    let mut chimneys: Vec<ChimneyRow> = Vec::new();
    let mut double_import: Vec<ChimneyRow> = Vec::new();
    let mut stops: Vec<RoofStop> = Vec::new();
    let mut seq_by_route: HashMap<&str, i64> = HashMap::new();

    for house in 0..HOUSES {
        let city = CITIES[house % CITIES.len()];
        let street = STREETS[(house / CITIES.len()) % STREETS.len()];
        let number = house / (CITIES.len() * STREETS.len()) + 1;
        let address = format!("{number} {street}, {city}");

        let r = random.next();
        let flue_count = if r < 0.008 { 2 } else if r < 0.01 { 3 } else { 1 };

        for flue in &FLUES[..flue_count] {
            let status = if random.next() < 0.2 { "BRICKED" } else { "ACTIVE" };
            let surveyed_in = 1990 + (random.next() * 35.0).floor() as i64;
            chimneys.push(ChimneyRow {
                id: chimneys.len() as i64 + 1,
                address: address.clone(),
                flue: flue.to_string(),
                status: status.to_string(),
                surveyed_in,
            });

            if random.next() < 0.006 {
                double_import.push(ChimneyRow {
                    id: 0,
                    address: address.clone(),
                    flue: flue.to_string(),
                    status: status.to_string(),
                    surveyed_in: 2009,
                });
            }

            let seq = seq_by_route.entry(city).or_insert(0);
            *seq += 1;
            stops.push(RoofStop {
                route: city.to_string(),
                seq: *seq,
                address: address.clone(),
                flue: flue.to_string(),
            });
        }
    }

    for row in double_import {
        let id = chimneys.len() as i64 + 1;
        chimneys.push(ChimneyRow { id, ..row });
    }

    World { chimneys, stops }
}
