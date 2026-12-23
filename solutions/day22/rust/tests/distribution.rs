use water_network::{
    AllocationProposal, ChristmasTown, Consumer, ForecastOptimizer, Priority, Reading,
    WaterNetwork, distribute,
};

#[test]
fn everyone_is_served_when_the_reservoir_is_full() {
    let night = distribute(
        10_000,
        &[
            AllocationProposal::new(Consumer::Homes, 1_200, Priority::High),
            AllocationProposal::new(Consumer::Repairs, 500, Priority::Normal),
            AllocationProposal::new(Consumer::Factory, 1_300, Priority::Normal),
        ],
    );

    assert_eq!(night.delivered(Consumer::Homes), 1_200);
    assert_eq!(night.delivered(Consumer::Repairs), 500);
    assert_eq!(night.delivered(Consumer::Factory), 1_300);
    assert_eq!(night.remaining_litres, 7_000);
}

#[test]
fn higher_priority_is_served_first() {
    let night = distribute(
        4_000,
        &[
            AllocationProposal::new(Consumer::Factory, 3_000, Priority::Low),
            AllocationProposal::new(Consumer::Homes, 3_000, Priority::Critical),
        ],
    );

    assert_eq!(night.delivered(Consumer::Homes), 3_000);
    assert_eq!(night.delivered(Consumer::Factory), 1_000);
}

#[test]
fn a_shortage_is_shared_in_proportion_to_the_requests() {
    let night = distribute(
        3_000,
        &[
            AllocationProposal::new(Consumer::Homes, 2_000, Priority::Normal),
            AllocationProposal::new(Consumer::Repairs, 4_000, Priority::Normal),
        ],
    );

    assert_eq!(night.delivered(Consumer::Homes), 1_000);
    assert_eq!(night.delivered(Consumer::Repairs), 2_000);
    assert_eq!(night.remaining_litres, 0);
}

#[test]
fn a_litre_that_cannot_be_split_stays_in_the_reservoir() {
    let night = distribute(
        1,
        &[
            AllocationProposal::new(Consumer::Homes, 2, Priority::Critical),
            AllocationProposal::new(Consumer::Repairs, 2, Priority::Critical),
        ],
    );

    assert_eq!(night.total_delivered() + night.remaining_litres, 1);
}

#[test]
fn homes_get_a_margin_on_cold_nights() {
    let town = ChristmasTown::new(ForecastOptimizer);

    let night = town.night(&WaterNetwork::new(
        20_000,
        vec![
            Reading::new(Consumer::Homes, 1_000),
            Reading::new(Consumer::Repairs, 400),
        ],
    ));

    assert_eq!(night.delivered(Consumer::Homes), 1_100);
    assert_eq!(night.delivered(Consumer::Repairs), 400);
}
