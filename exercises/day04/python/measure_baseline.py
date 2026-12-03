from argparse import ArgumentParser
from statistics import median
from time import perf_counter

from water_network.repository import FakeStationRepository
from water_network.scenario import create_scenario
from water_network.service import get_health_report


def measure_baseline(station_count: int) -> None:
    repository = FakeStationRepository(*create_scenario(station_count), latency_seconds=0.002)
    durations = []
    for _ in range(10):
        repository.reset_counters()
        start = perf_counter()
        get_health_report(repository)
        durations.append(perf_counter() - start)

    print(f"Stations: {station_count}")
    print(f"Median duration: {median(durations) * 1000:.2f} ms")
    print(f"Repository calls: {repository.get_all_calls}")
    print(f"Single measurement calls: {repository.single_measurement_calls}")
    print(f"Batch measurement calls: {repository.batch_measurement_calls}")


if __name__ == "__main__":
    parser = ArgumentParser()
    parser.add_argument("stations", type=int, nargs="?", default=100)
    measure_baseline(parser.parse_args().stations)
