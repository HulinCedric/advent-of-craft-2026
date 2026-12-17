namespace ChristmasTown.Payroll;

internal static class Roster
{
    public static readonly Week PeakWeek = new(new DateOnly(2026, 12, 7));

    // Day shift
    public static readonly Elf Cocoa = new("e11", "Cocoa", 12.00, 38, 14, false, false);
    public static readonly Elf Mistletoe = new("e12", "Mistletoe", 13.50, 44, 12, false, false);
    public static readonly Elf Frost = new("e13", "Frost", 11.00, 20, 13, false, false);
    public static readonly Elf Ginger = new("e14", "Ginger", 14.00, 40, 12, false, true);
    public static readonly Elf Bauble = new("e15", "Bauble", 15.00, 52, 9, false, false);

    // Night shift
    public static readonly Elf Pudding = new("e16", "Pudding", 12.50, 38, 9, true, false);
    public static readonly Elf Candle = new("e17", "Candle", 13.00, 36, 8, true, false);
    public static readonly Elf Wick = new("e18", "Wick", 12.00, 40, 7, true, false);
    public static readonly Elf Tassel = new("e19", "Tassel", 12.50, 42, 10, true, true);
    public static readonly Elf Ember = new("e20", "Ember", 13.00, 40, 12, true, true);
    public static readonly Elf Cinder = new("e21", "Cinder", 12.00, 50, 5, true, false);

    public static readonly IReadOnlyList<Elf> DayElves = [Cocoa, Mistletoe, Frost, Ginger, Bauble];
    public static readonly IReadOnlyList<Elf> NightElves = [Pudding, Candle, Wick, Tassel, Ember];
    public static readonly IReadOnlyList<Elf> HeavyTimesheets = [Bauble, Cinder];
}
