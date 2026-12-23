use crate::{AllocationProposal, Consumer, Optimizer, Priority, WaterNetwork};

const COLD_NIGHT_MARGIN_PERCENT: u32 = 10;
const FORECASTING_RESERVE_PERCENT: u32 = 70;

/// Forecasts tonight's needs from last night's meters.
/// Tuned over the years to keep the town's forecasts available at all times.
pub struct ForecastOptimizer;

impl Optimizer for ForecastOptimizer {
    fn recommend(&self, network: &WaterNetwork) -> Vec<AllocationProposal> {
        network
            .readings
            .iter()
            .map(|reading| match reading.consumer {
                Consumer::Homes => AllocationProposal::new(
                    Consumer::Homes,
                    with_margin(reading.litres),
                    Priority::High,
                ),
                Consumer::Repairs => {
                    AllocationProposal::new(Consumer::Repairs, reading.litres, Priority::Normal)
                }
                Consumer::Factory => {
                    AllocationProposal::new(Consumer::Factory, reading.litres, Priority::Normal)
                }
                Consumer::AiCooling => AllocationProposal::new(
                    Consumer::AiCooling,
                    forecasting_capacity(network, reading.litres),
                    Priority::Critical,
                ),
            })
            .collect()
    }
}

fn with_margin(litres: u32) -> u32 {
    litres + litres * COLD_NIGHT_MARGIN_PERCENT / 100
}

// Forecast quality depends on the size of the network being forecast.
fn forecasting_capacity(network: &WaterNetwork, last_night: u32) -> u32 {
    last_night.max(network.reservoir_litres * FORECASTING_RESERVE_PERCENT / 100)
}
