use std::fmt;

use crate::invalid_argument::InvalidArgument;
use crate::reindeer::Reindeer;

/// Default implementation of the [`Reindeer`] trait.
///
/// Encapsulates the state of a single reindeer entity within the
/// Christmas Town scheduling domain.
#[derive(Debug, Clone)]
pub struct ReindeerImpl {
    identifier: String,
    name: String,
    speed_rating: f64,
    lead_reindeer: bool,
    fit_for_duty: bool,
}

impl ReindeerImpl {
    /// Constructs a new `ReindeerImpl` instance.
    ///
    /// # Errors
    /// [`InvalidArgument`] if any parameter is invalid.
    pub fn new(
        identifier: &str,
        name: &str,
        speed_rating: f64,
        lead_reindeer: bool,
        fit_for_duty: bool,
    ) -> Result<Self, InvalidArgument> {
        if identifier.trim().is_empty() {
            return Err(InvalidArgument("Reindeer identifier must not be null or blank".to_string()));
        }
        if name.trim().is_empty() {
            return Err(InvalidArgument("Reindeer name must not be null or blank".to_string()));
        }
        if speed_rating <= 0.0 {
            return Err(InvalidArgument(format!("Speed rating must be positive, got: {speed_rating}")));
        }
        Ok(Self {
            identifier: identifier.to_string(),
            name: name.to_string(),
            speed_rating,
            lead_reindeer,
            fit_for_duty,
        })
    }
}

impl Reindeer for ReindeerImpl {
    fn identifier(&self) -> &str {
        &self.identifier
    }

    fn name(&self) -> &str {
        &self.name
    }

    fn speed_rating(&self) -> f64 {
        self.speed_rating
    }

    fn is_lead_reindeer(&self) -> bool {
        self.lead_reindeer
    }

    fn is_fit_for_duty(&self) -> bool {
        self.fit_for_duty
    }
}

impl PartialEq for ReindeerImpl {
    fn eq(&self, other: &Self) -> bool {
        self.identifier == other.identifier
    }
}

impl fmt::Display for ReindeerImpl {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        write!(
            f,
            "Reindeer[id={}, name={}, speed={:.1}, lead={}, fit={}]",
            self.identifier, self.name, self.speed_rating, self.lead_reindeer, self.fit_for_duty
        )
    }
}
