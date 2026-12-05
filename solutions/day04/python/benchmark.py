from statistics import median
from timeit import repeat
import tracemalloc

from water_network.repository import FakeStationRepository
from water_network.scenario import create_scenario
from water_network.service import get_health_report


def benchmark(station_count: int) -> None:
    repository = FakeStationRepository(*create_scenario(station_count))
    runs = 100
    durations = repeat(lambda: get_health_report(repository), number=runs, repeat=5)

    tracemalloc.start()
    get_health_report(repository)
    _, peak_bytes = tracemalloc.get_traced_memory()
    tracemalloc.stop()

    print(f"{station_count:4} stations: {median(durations) * 1000 / runs:.3f} ms/report,"
          f" {peak_bytes} peak traced bytes")


if __name__ == "__main__":
    for count in (10, 100, 1000):
        benchmark(count)
