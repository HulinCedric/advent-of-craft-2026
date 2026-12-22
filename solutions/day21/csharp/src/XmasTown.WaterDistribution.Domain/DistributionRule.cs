namespace XmasTown.WaterDistribution.Domain;

public static class DistributionRule
{
    public static IReadOnlyList<WaterAllocation> Plan(
        IEnumerable<WaterZone> zones,
        int availableLitres)
    {
        var remainingLitres = availableLitres;
        var allocations = new List<WaterAllocation>();

        foreach (var zone in zones.OrderByDescending(zone => zone.Priority))
        {
            if (remainingLitres <= 0)
            {
                break;
            }

            var litres = Math.Min(zone.RequestedLitres, remainingLitres);
            if (litres <= 0)
            {
                continue;
            }

            allocations.Add(new WaterAllocation(
                zone.Id,
                zone.Name,
                litres,
                zone.Priority));
            remainingLitres -= litres;
        }

        return allocations;
    }
}
