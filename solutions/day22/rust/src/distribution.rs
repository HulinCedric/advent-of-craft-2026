use std::collections::HashMap;

use crate::{AllocationProposal, Consumer, Need, NightResult};

const SERVING_ORDER: [Need; 2] = [Need::Essential, Need::Discretionary];

pub fn distribute(reservoir_litres: u32, proposals: &[AllocationProposal]) -> NightResult {
    let mut deliveries = HashMap::new();
    let mut remaining = reservoir_litres;

    for need in SERVING_ORDER {
        let tier = tier_of(need, proposals);
        let short_tier = demand_of(&tier) > u64::from(remaining);
        let served = serve(&tier, remaining);
        remaining -= served.values().sum::<u32>();
        deliveries.extend(served);
        if short_tier {
            break;
        }
    }

    NightResult::new(deliveries, remaining)
}

fn tier_of(need: Need, proposals: &[AllocationProposal]) -> Vec<&AllocationProposal> {
    proposals
        .iter()
        .filter(|proposal| proposal.consumer.need() == need)
        .collect()
}

fn demand_of(tier: &[&AllocationProposal]) -> u64 {
    tier.iter()
        .map(|proposal| u64::from(proposal.requested_litres))
        .sum()
}

fn serve(tier: &[&AllocationProposal], available: u32) -> HashMap<Consumer, u32> {
    let demand = demand_of(tier);
    tier.iter()
        .map(|proposal| {
            let litres = if demand <= u64::from(available) {
                proposal.requested_litres
            } else {
                share_rounded_down(available, proposal.requested_litres, demand)
            };
            (proposal.consumer, litres)
        })
        .collect()
}

fn share_rounded_down(available: u32, requested: u32, demand: u64) -> u32 {
    (u64::from(available) * u64::from(requested) / demand) as u32
}
