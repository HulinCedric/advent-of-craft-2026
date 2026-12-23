//! Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.
//! Usage: cargo run [-- 10000]

fn main() {
    let nights = std::env::args()
        .nth(1)
        .map(|nights| nights.parse().expect("the number of nights to simulate"))
        .unwrap_or(10_000);
    water_network::simulation::run(nights);
}
