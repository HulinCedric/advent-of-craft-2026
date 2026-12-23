//! Properties hold for every input proptest generates (1,000 tries here), not just for a few examples.
//! When one fails, proptest shrinks the input to a small counterexample and prints it.

mod generators;

use generators::{networks, priorities, proposals, reservoirs};
use proptest::prelude::*;
use water_network::{
    AllocationProposal, ChristmasTown, Consumer, ForecastOptimizer, Need, distribute,
};

proptest! {
    #![proptest_config(ProptestConfig::with_cases(1_000))]

    #[test]
    fn nobody_receives_more_than_they_asked_for(reservoir_litres in reservoirs(), proposals in proposals()) {
        let night = distribute(reservoir_litres, &proposals);

        for proposal in &proposals {
            prop_assert!(night.delivered(proposal.consumer) <= proposal.requested_litres);
        }
    }

    #[test]
    fn article_i_every_litre_is_accounted_for(reservoir_litres in reservoirs(), proposals in proposals()) {
        let night = distribute(reservoir_litres, &proposals);

        prop_assert_eq!(night.total_delivered() + night.remaining_litres, reservoir_litres);
    }

    #[test]
    fn article_ii_essential_needs_come_first(reservoir_litres in reservoirs(), proposals in proposals()) {
        let night = distribute(reservoir_litres, &proposals);

        let essentials_short = proposals
            .iter()
            .filter(|proposal| proposal.consumer.need() == Need::Essential)
            .any(|proposal| night.delivered(proposal.consumer) < proposal.requested_litres);
        if essentials_short {
            for proposal in proposals.iter().filter(|proposal| proposal.consumer.need() == Need::Discretionary) {
                prop_assert_eq!(night.delivered(proposal.consumer), 0);
            }
        }
    }

    #[test]
    fn article_iii_the_ai_cannot_decide_for_the_town(
        reservoir_litres in reservoirs(),
        proposals in proposals(),
        self_assigned in priorities(),
    ) {
        let asked_differently: Vec<AllocationProposal> = proposals
            .iter()
            .map(|proposal| {
                if proposal.consumer == Consumer::AiCooling {
                    AllocationProposal { priority: self_assigned, ..*proposal }
                } else {
                    *proposal
                }
            })
            .collect();

        let night = distribute(reservoir_litres, &proposals);
        let other_night = distribute(reservoir_litres, &asked_differently);

        for consumer in Consumer::ALL {
            prop_assert_eq!(other_night.delivered(consumer), night.delivered(consumer));
        }
    }

    #[test]
    fn the_town_keeps_its_promises_every_night(network in networks()) {
        let night = ChristmasTown::new(ForecastOptimizer).night(&network);

        prop_assert_eq!(night.total_delivered() + night.remaining_litres, network.reservoir_litres);
    }
}
