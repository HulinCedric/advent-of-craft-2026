package town.xmas.water;

import java.util.ArrayList;
import java.util.Collections;

public final class MeasureBaseline {
    private MeasureBaseline() {}

    public static void main(String[] args) {
        int stationCount = args.length == 0 ? 100 : Integer.parseInt(args[0]);
        var scenario = ScenarioFactory.create(stationCount);
        var repository = new FakeStationRepository(
            scenario.stations(),
            scenario.measurements());
        repository.setArtificialLatencyMillis(2);
        var service = new StationHealthService(repository);
        var durations = new ArrayList<Double>();

        for (int run = 0; run < 10; run++) {
            repository.resetCounters();
            long startedAt = System.nanoTime();
            service.getHealthReport();
            durations.add((System.nanoTime() - startedAt) / 1_000_000.0);
        }

        Collections.sort(durations);
        System.out.printf("Stations: %d%n", stationCount);
        System.out.printf("Median duration: %.2f ms%n", durations.get(durations.size() / 2));
        System.out.printf("Repository calls: %d%n", repository.getGetAllCalls());
        System.out.printf("Single measurement calls: %d%n", repository.getGetLatestMeasurementCalls());
        System.out.printf("Batch measurement calls: %d%n", repository.getGetLatestMeasurementsCalls());
    }
}
