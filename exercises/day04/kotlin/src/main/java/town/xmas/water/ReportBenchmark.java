package town.xmas.water;

import org.openjdk.jmh.annotations.*;
import java.util.List;

@State(Scope.Thread)
public class ReportBenchmark {
    @Param({"10", "100", "1000"})
    public int stationCount;
    private StationHealthService service;

    @Setup
    public void setup() {
        var scenario = ScenarioKt.createScenario(stationCount);
        service = new StationHealthService(new FakeStationRepository(scenario, 0));
    }

    @Benchmark
    public List<StationHealth> buildReport() {
        return service.getHealthReport();
    }
}
