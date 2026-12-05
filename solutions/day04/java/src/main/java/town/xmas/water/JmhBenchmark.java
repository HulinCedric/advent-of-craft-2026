package town.xmas.water;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.OptionsBuilder;

@State(Scope.Thread)
public class JmhBenchmark {
    @Param({"10", "100", "1000"})
    public int stationCount;

    private StationHealthService service;

    @Setup
    public void setup() {
        var scenario = ScenarioFactory.create(stationCount);
        service = new StationHealthService(
            new FakeStationRepository(scenario.stations(), scenario.measurements()));
    }

    @Benchmark
    public Object buildReport() {
        return service.getHealthReport();
    }

    public static void main(String[] args) throws RunnerException {
        var options = new OptionsBuilder()
            .include(JmhBenchmark.class.getSimpleName())
            .forks(1)
            .build();
        new Runner(options).run();
    }
}
