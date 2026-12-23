from water_network.distribution import distribute
from water_network.night_result import NightResult
from water_network.optimizer import Optimizer
from water_network.water_network import WaterNetwork


class ChristmasTown:
    def __init__(self, optimizer: Optimizer) -> None:
        self._optimizer = optimizer

    def night(self, network: WaterNetwork) -> NightResult:
        proposals = self._optimizer.recommend(network)
        return distribute(network.reservoir_litres, proposals)
