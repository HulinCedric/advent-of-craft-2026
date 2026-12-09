#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub enum Route {
    NorthAtlantic,
    ArcticCircle,
    SouthPacific,
}

impl Route {
    pub const ALL: [Route; 3] = [Route::NorthAtlantic, Route::ArcticCircle, Route::SouthPacific];
}

#[derive(Debug, Clone, PartialEq, Eq)]
pub struct Sleigh {
    pub call_sign: String,
    pub load_kg: u32,
    pub reindeer: u32,
    pub route: Route,
}

impl Sleigh {
    pub fn new(call_sign: &str, load_kg: u32, reindeer: u32, route: Route) -> Self {
        Self { call_sign: call_sign.to_string(), load_kg, reindeer, route }
    }
}

#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct Forecast {
    pub stormy: bool,
    pub foggy: bool,
}

impl Forecast {
    pub fn clear() -> Self {
        Self { stormy: false, foggy: false }
    }

    pub fn storm() -> Self {
        Self { stormy: true, foggy: false }
    }

    pub fn fog() -> Self {
        Self { stormy: false, foggy: true }
    }
}
