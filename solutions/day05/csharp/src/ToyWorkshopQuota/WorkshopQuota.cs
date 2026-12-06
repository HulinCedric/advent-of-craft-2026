namespace ChristmasTown.Quota;

public static class WorkshopQuota
{
    private const int Quota = 50;

    public static IReadOnlyList<string> WorkshopsUnderQuota(IReadOnlyList<Adjustment> adjustments) =>
        adjustments
            .GroupBy(a => a.Workshop)
            .Where(g => g.Sum(a => a.Units) < Quota)
            .Select(g => g.Key)
            .Order(StringComparer.Ordinal)
            .ToList();
}
