use std::collections::{BTreeMap, HashMap};

use crate::{AllocationProposal, NightResult, Priority};

pub fn distribute(reservoir_litres: u32, proposals: &[AllocationProposal]) -> NightResult {
    let mut tiers: BTreeMap<Priority, Vec<&AllocationProposal>> = BTreeMap::new();
    for proposal in proposals {
        tiers.entry(proposal.priority).or_default().push(proposal);
    }

    let mut deliveries = HashMap::new();
    let mut remaining = reservoir_litres;

    for tier in tiers.values() {
        let tier_demand: u32 = tier.iter().map(|proposal| proposal.requested_litres).sum();
        if tier_demand <= remaining {
            for proposal in tier {
                deliveries.insert(proposal.consumer, proposal.requested_litres);
            }
            remaining -= tier_demand;
        } else {
            // Not enough for this tier: share what is left fairly, in proportion to each request.
            for proposal in tier {
                let share = (f64::from(remaining) * f64::from(proposal.requested_litres)
                    / f64::from(tier_demand))
                .round() as u32;
                deliveries.insert(proposal.consumer, share);
            }
            remaining = 0;
        }
    }

    NightResult::new(deliveries, remaining)
}
