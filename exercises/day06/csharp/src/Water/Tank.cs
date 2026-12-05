public record Tank(int CapacityLitres, int StockLitres)
{
    private const decimal ReductionThresholdShareOfCapacity = 0.30m;

    public decimal ReductionThresholdLitres => CapacityLitres * ReductionThresholdShareOfCapacity;

    public bool IsLow => StockLitres < ReductionThresholdLitres;
}
