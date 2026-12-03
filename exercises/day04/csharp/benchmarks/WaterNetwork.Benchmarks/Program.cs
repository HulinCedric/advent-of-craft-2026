using BenchmarkDotNet.Attributes;
using BenchmarkDotNet.Running;
using WaterNetwork;

BenchmarkRunner.Run<StationHealthBenchmark>();

[MemoryDiagnoser]
public class StationHealthBenchmark
{
    private StationHealthService _service = null!;

    [Params(10, 100, 1_000)]
    public int StationCount { get; set; }

    [GlobalSetup]
    public void Setup()
    {
        var scenario = ScenarioFactory.Create(StationCount);
        var repository = new FakeStationRepository(
            scenario.Stations,
            scenario.Measurements);
        _service = new StationHealthService(repository);
    }

    [Benchmark]
    public IReadOnlyList<StationHealth> BuildReport()
        => _service.GetHealthReport();
}

