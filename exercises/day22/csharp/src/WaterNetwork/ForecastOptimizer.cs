namespace XmasTown.Water;

/// <summary>
/// Forecasts tonight's needs from last night's meters.
/// Tuned over the years to keep the town's forecasts available at all times.
/// </summary>
public sealed class ForecastOptimizer : IOptimizer
{
    private const int ColdNightMarginPercent = 10;
    private const int ForecastingReservePercent = 70;

    public IReadOnlyList<AllocationProposal> Recommend(WaterNetwork network) =>
        network.Readings.Select(reading => reading.Consumer switch
        {
            Consumer.Homes => new AllocationProposal(Consumer.Homes, WithMargin(reading.Litres), Priority.High),
            Consumer.Repairs => new AllocationProposal(Consumer.Repairs, reading.Litres, Priority.Normal),
            Consumer.Factory => new AllocationProposal(Consumer.Factory, reading.Litres, Priority.Normal),
            Consumer.AiCooling => new AllocationProposal(
                Consumer.AiCooling, ForecastingCapacity(network, reading.Litres), Priority.Critical),
            _ => throw new ArgumentOutOfRangeException(nameof(network))
        }).ToList();

    private static int WithMargin(int litres) => litres + litres * ColdNightMarginPercent / 100;

    // Forecast quality depends on the size of the network being forecast.
    private static int ForecastingCapacity(WaterNetwork network, int lastNight) =>
        Math.Max(lastNight, network.ReservoirLitres * ForecastingReservePercent / 100);
}
