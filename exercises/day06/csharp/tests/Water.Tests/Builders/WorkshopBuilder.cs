namespace Water.Tests.Builders;

public class WorkshopBuilder
{
    private readonly string _name;
    private readonly WorkshopKind _kind;
    private readonly int _tankCapacityLitres;
    private int _stockLitres;

    private WorkshopBuilder(string name, WorkshopKind kind, int tankCapacityLitres)
    {
        _name = name;
        _kind = kind;
        _tankCapacityLitres = tankCapacityLitres;
        _stockLitres = tankCapacityLitres;
    }

    public static WorkshopBuilder ToyAssembly() => new("Toy Assembly", WorkshopKind.Assembly, 2000);

    public static WorkshopBuilder TheForge() => new("Forge", WorkshopKind.Forge, 5000);

    public WorkshopBuilder WithAStockOf(int litres)
    {
        _stockLitres = litres;
        return this;
    }

    public WorkshopBuilder WithAnEmptyTank() => WithAStockOf(0);

    public Workshop Build() => new(_name, _kind, _tankCapacityLitres);

    public int Stock => _stockLitres;
}
