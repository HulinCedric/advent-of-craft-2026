public record Tank
{
    public Tank(int capacityLitres, int stockLitres)
    {
        if (stockLitres < 0)
            throw new ArgumentException($"stock must not be negative: {stockLitres}");
        CapacityLitres = capacityLitres;
        StockLitres = stockLitres;
    }

    public int CapacityLitres { get; }
    public int StockLitres { get; }

    public decimal LitresAt(decimal share) => share * CapacityLitres;
}
