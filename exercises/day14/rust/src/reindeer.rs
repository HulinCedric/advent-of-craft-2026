use std::fmt::Debug;
use std::sync::Arc;

/// Represents a reindeer in the Christmas Town sleigh scheduling system.
///
/// This trait defines the contract for all reindeer entities that
/// participate in the annual sleigh scheduling operation.
///
/// Author: Christmas Town Engineering Team. Since: 1.0.0.
/// See also: `ReindeerImpl`, `ReindeerFactory`.
pub trait Reindeer: Debug + Send + Sync {
    /// The unique identifier of this reindeer, never blank.
    fn identifier(&self) -> &str;

    /// The name of this reindeer, never blank.
    fn name(&self) -> &str;

    /// The speed rating of this reindeer in miles per hour, must be greater than zero.
    fn speed_rating(&self) -> f64;

    /// Whether this reindeer is the lead reindeer (Rudolph).
    fn is_lead_reindeer(&self) -> bool;

    /// Whether this reindeer is currently fit for duty.
    fn is_fit_for_duty(&self) -> bool;

    /// Two reindeer are the same when they share an identifier.
    fn same_as(&self, other: &dyn Reindeer) -> bool {
        self.identifier() == other.identifier()
    }
}

/// A shared, thread-safe handle on a reindeer.
pub type ReindeerRef = Arc<dyn Reindeer>;
