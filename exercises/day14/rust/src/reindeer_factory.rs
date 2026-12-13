use std::sync::Arc;

use crate::reindeer::ReindeerRef;
use crate::reindeer_builder::ReindeerBuilder;

/// Factory for creating [`Reindeer`](crate::reindeer::Reindeer) instances.
///
/// Centralizes reindeer creation logic for the Christmas Town domain.
pub struct ReindeerFactory;

impl ReindeerFactory {
    /// Creates the full standard team of nine reindeer, as a shared read-only slice.
    pub fn create_standard_team() -> Arc<[ReindeerRef]> {
        Arc::from([
            Self::create("Rudolph", 55.0, true),
            Self::create("Dasher", 42.5, false),
            Self::create("Dancer", 41.0, false),
            Self::create("Prancer", 43.2, false),
            Self::create("Vixen", 39.8, false),
            Self::create("Comet", 44.1, false),
            Self::create("Cupid", 40.5, false),
            Self::create("Donner", 42.0, false),
            Self::create("Blitzen", 41.7, false),
        ])
    }

    fn create(name: &str, speed: f64, is_lead: bool) -> ReindeerRef {
        let mut builder = ReindeerBuilder::a_reindeer();
        builder.with_identifier(&format!("R-{name}")).with_name(name).with_speed_rating(speed);
        if is_lead {
            builder.as_lead_reindeer();
        }
        builder.build().expect("the standard team is valid")
    }
}
