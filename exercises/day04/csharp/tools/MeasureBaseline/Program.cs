using System.Diagnostics;
using WaterNetwork;

var stationCount = args.Length == 0 ? 100 : int.Parse(args[0]);
var scenario = ScenarioFactory.Create(stationCount);
var repository = new FakeStationRepository(
    scenario.Stations,
    scenario.Measurements)
{
    ArtificialLatency = TimeSpan.FromMilliseconds(2)
};
var service = new StationHealthService(repository);
var durations = new List<double>();

for (var run = 0; run < 10; run++)
{
    repository.ResetCounters();
    var stopwatch = Stopwatch.StartNew();
    service.GetHealthReport();
    stopwatch.Stop();
    durations.Add(stopwatch.Elapsed.TotalMilliseconds);
}

durations.Sort();
Console.WriteLine($"Stations: {stationCount}");
Console.WriteLine($"Median duration: {durations[durations.Count / 2]:F2} ms");
Console.WriteLine($"Repository calls: {repository.GetAllCalls}");
Console.WriteLine($"Single measurement calls: {repository.GetLatestMeasurementCalls}");
Console.WriteLine($"Batch measurement calls: {repository.GetLatestMeasurementsCalls}");

