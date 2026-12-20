namespace ControlCenter;

public record TownSystem(string Id, string Name, string Status)
{
    public static readonly IReadOnlyList<TownSystem> All =
    [
        new("frost-reservoir", "Frost Reservoir", "restored"),
        new("payroll", "Payroll", "restored"),
        new("control-center", "Control Center", "in-progress"),
        new("water-network", "Water network", "in-progress"),
        new("factory", "Factory", "in-progress"),
        new("sleigh-dispatch", "Sleigh dispatch", "in-progress"),
    ];
}
