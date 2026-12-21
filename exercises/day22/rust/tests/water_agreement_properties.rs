//! Properties hold for every input proptest generates (1,000 tries here), not just for a few examples.
//! When one fails, proptest shrinks the input to a small counterexample and prints it.

mod generators;

use generators::{proposals, reservoirs};
use proptest::prelude::*;
use water_network::distribute;

proptest! {
    #![proptest_config(ProptestConfig::with_cases(1_000))]

    #[test]
    fn nobody_receives_more_than_they_asked_for(reservoir_litres in reservoirs(), proposals in proposals()) {
        let night = distribute(reservoir_litres, &proposals);

        for proposal in &proposals {
            prop_assert!(night.delivered(proposal.consumer) <= proposal.requested_litres);
        }
    }
}
