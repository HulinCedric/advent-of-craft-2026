using Microsoft.EntityFrameworkCore;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.WaterDistribution.Persistence;

public sealed class SqlZoneRepository(WaterTownDbContext db) : IZoneRepository
{
    public async Task<IReadOnlyList<WaterZone>> ListZonesAsync(
        CancellationToken cancellationToken)
    {
        var rows = await db.Zones
            .AsNoTracking()
            .ToListAsync(cancellationToken);

        return rows
            .Select(zone => new WaterZone(
                zone.Id,
                zone.Name,
                zone.RequestedLitres,
                (ZonePriority)zone.Priority))
            .ToArray();
    }
}
