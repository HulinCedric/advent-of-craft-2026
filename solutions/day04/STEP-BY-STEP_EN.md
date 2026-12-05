# Day 04: Measure the impact of a remote call on water network monitoring

The report already gives the right pressures and dates. When you change the code, what improves: readability, speed, or both? Measure the same report before and after to tell the difference.

## Step 1: Choose realistic volumes

From the C# starting folder, run the tests, then measure the report at three sizes. In your own application, choose sizes that reflect usage: a small network, a typical load, and a plausible peak.

```shell
dotnet test
dotnet run --project tools/MeasureBaseline -- 10
dotnet run --project tools/MeasureBaseline -- 100
dotnet run --project tools/MeasureBaseline -- 1000
```

Keep the median duration across ten runs and the call counts for one report at each size. The station list is fetched once at all three sizes. Individual measurement calls go from 10 to 100 to 1,000.

Write these results down in a `bench.md` next to the code, one section per state of the code. You’ll add to it after each change. An example for 1,000 stations:

```markdown
## Before any change

Stations: 1000
Median duration: 15622.95 ms
Repository calls: 1
Single measurement calls: 1000
Batch measurement calls: 0
```

## Step 2: Change what costs a call

In `GetHealthReport`, replacing `foreach` with `Select` would change the shape of the code. As long as the remote read stays inside the loop, the count won’t budge. Fetch the measurements together instead:

```csharp
        var stations = repository.GetAll();
        var measurements = repository.GetLatestMeasurements(
            stations.Select(station => station.Id).ToArray());
```

To build the rows, iterate over **the stations** and look up each measurement by ID in the dictionary. If you iterate over measurements, a station without a reading disappears. Test a first station with no reading followed by one with a reading: both names should stay in order, and the first row should have pressure `0` and a `null` timestamp.

```csharp
    [Fact]
    public void Keeps_station_names_and_order_when_only_some_have_measurements()
    {
        var dry = new Station(Guid.NewGuid(), "Dry station");
        var pumping = new Station(Guid.NewGuid(), "Pumping station");
        var recordedAt = new DateTimeOffset(2026, 12, 24, 8, 0, 0, TimeSpan.Zero);
        var repository = new FakeStationRepository(
            [dry, pumping],
            new Dictionary<Guid, Measurement> { [pumping.Id] = new(pumping.Id, 4.2, recordedAt) });

        var report = new StationHealthService(repository).GetHealthReport();

        Assert.Equal(
            new[] { new StationHealth(dry.Name, 0, null), new StationHealth(pumping.Name, 4.2, recordedAt) },
            report);
    }
```

**Warning: running calls in parallel doesn’t remove them.** Ask an AI to make it "faster" with no other criterion, and it will happily run the single reads in parallel (`Parallel.ForEach`, `AsParallel()`). The median drops, but the counter stays at 1,000 single calls, and the remote service now gets them almost all at once. The waiting time goes down, the resources used don’t: measure the gain in calls.

## Step 3: Repeat the same benchmark

Rerun the tests and the three measurement commands from step 1 with the same configuration. Add a section to `bench.md` and compare medians at matching volumes. For example, on a developer laptop:

| Stations | Median, before → after | Station list reads, before → after | Single calls, before → after | Batch calls, before → after |
|---:|---:|---:|---:|---:|
| 10 | 171 ms → 31 ms | 1 → 1 | 10 → 0 | 0 → 1 |
| 100 | 1,576 ms → 32 ms | 1 → 1 | 100 → 0 | 0 → 1 |
| 1,000 | 15,623 ms → 32 ms | 1 → 1 | 1,000 → 0 | 0 → 1 |

Your durations depend on your machine; the counts don’t.

Also compare the medians across sizes. Before, they grew with the number of stations. After, they stay roughly the same at 10, 100 and 1,000 stations: the report makes two remote calls whatever the size of the network. A duration that no longer depends on volume is the signature of a removed N+1.

A shorter duration alone doesn’t prove the calls are gone. The counters show that; the tests check that the report is still correct. You can stop here.

To compare computation time and allocations as well, run BenchmarkDotNet before and after the change:

```shell
dotnet run -c Release --project benchmarks/WaterNetwork.Benchmarks
```

This benchmark doesn’t simulate remote latency. Compare its results against each other, not against `MeasureBaseline` timings.

## Going further

Got five more minutes? Give row construction a name. `StationHealth.From` tells you what you’re building and keeps the two defaults together:

```csharp
    public static StationHealth From(Station station, Measurement? measurement)
        => new(station.Name, measurement?.Pressure ?? 0, measurement?.RecordedAt);
```

Rerun the tests. The call counts should stay the same: this time the payoff is being able to read the code and see its intent.

## You should end up with

The models (`Models.cs`):

```csharp
namespace WaterNetwork;

public sealed record Station(Guid Id, string Name);
public sealed record Measurement(Guid StationId, double Pressure, DateTimeOffset RecordedAt);
public sealed record StationHealth(string StationName, double Pressure, DateTimeOffset? RecordedAt)
{
    public static StationHealth From(Station station, Measurement? measurement)
        => new(station.Name, measurement?.Pressure ?? 0, measurement?.RecordedAt);
}
```

The service (`StationHealthService.cs`):

```csharp
namespace WaterNetwork;

public sealed class StationHealthService(IStationRepository repository)
{
    public IReadOnlyList<StationHealth> GetHealthReport()
    {
        var stations = repository.GetAll();
        var measurements = repository.GetLatestMeasurements(
            stations.Select(station => station.Id).ToArray());

        return stations
            .Select(station => StationHealth.From(station, measurements.GetValueOrDefault(station.Id)))
            .ToList();
    }
}
```

Solutions: [C#](../../solutions/day04/csharp) · [Java](../../solutions/day04/java) · [Kotlin](../../solutions/day04/kotlin) · [TypeScript](../../solutions/day04/typescript) · [Python](../../solutions/day04/python)

## Share your experience

- Which result made you change your mind about the code?
- Which refactoring would you keep even if the stopwatch didn’t move? Why?

## Recap

**What to remember:**

1. Measure at different volumes that are realistic for your application.
2. Use a benchmark before and after a refactoring to evaluate its effect.
3. A refactoring can change the shape of the code, improve a name, reveal intent, or increase performance. Choose a success criterion that fits the change you want to make.
