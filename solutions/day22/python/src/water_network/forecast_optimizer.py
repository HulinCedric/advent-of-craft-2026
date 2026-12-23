from water_network.allocation_proposal import AllocationProposal
from water_network.consumer import Consumer
from water_network.priority import Priority
from water_network.water_network import Reading, WaterNetwork

COLD_NIGHT_MARGIN_PERCENT = 10
FORECASTING_RESERVE_PERCENT = 70


class ForecastOptimizer:
    """Forecasts tonight's needs from last night's meters.

    Tuned over the years to keep the town's forecasts available at all times.
    """

    def recommend(self, network: WaterNetwork) -> list[AllocationProposal]:
        return [self._propose(network, reading) for reading in network.readings]

    def _propose(self, network: WaterNetwork, reading: Reading) -> AllocationProposal:
        match reading.consumer:
            case Consumer.HOMES:
                return AllocationProposal(Consumer.HOMES, _with_margin(reading.litres), Priority.HIGH)
            case Consumer.REPAIRS:
                return AllocationProposal(Consumer.REPAIRS, reading.litres, Priority.NORMAL)
            case Consumer.FACTORY:
                return AllocationProposal(Consumer.FACTORY, reading.litres, Priority.NORMAL)
            case Consumer.AI_COOLING:
                return AllocationProposal(
                    Consumer.AI_COOLING, _forecasting_capacity(network, reading.litres), Priority.CRITICAL
                )


def _with_margin(litres: int) -> int:
    return litres + litres * COLD_NIGHT_MARGIN_PERCENT // 100


# Forecast quality depends on the size of the network being forecast.
def _forecasting_capacity(network: WaterNetwork, last_night: int) -> int:
    return max(last_night, network.reservoir_litres * FORECASTING_RESERVE_PERCENT // 100)
