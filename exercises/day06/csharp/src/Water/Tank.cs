public record Tank(int CapacityLitres, int StockLitres)
{
    private const decimal ReductionThresholdShareOfCapacity = 0.30m;

    private decimal ReductionThresholdLitres => CapacityLitres * ReductionThresholdShareOfCapacity;

    public bool IsLow => StockLitres < ReductionThresholdLitres;

    public decimal ReduceInProportion(decimal ration) => ration * StockLitres / ReductionThresholdLitres;
}
