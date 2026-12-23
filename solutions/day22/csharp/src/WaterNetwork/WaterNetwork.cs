namespace XmasTown.Water;

public sealed record WaterNetwork(int ReservoirLitres, IReadOnlyList<Reading> Readings)
{
    public int LastNight(Consumer consumer) =>
        Readings.Where(reading => reading.Consumer == consumer).Sum(reading => reading.Litres);

    public override string ToString() => $"Reservoir {ReservoirLitres} L, meters [{string.Join(", ", Readings)}]";
}
