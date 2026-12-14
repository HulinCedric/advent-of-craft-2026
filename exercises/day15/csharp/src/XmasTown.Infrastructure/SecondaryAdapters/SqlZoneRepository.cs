using Microsoft.EntityFrameworkCore;
using XmasTown.Application.Ports;
using XmasTown.Domain;

namespace XmasTown.Infrastructure.SecondaryAdapters;

public sealed class SqlZoneRepository(WaterTownDbContext db) : IZoneRepository
{
    public async Task<IReadOnlyList<WaterZone>> ListDemandingZonesAsync(
        CancellationToken cancellationToken)
    {
        var rows = await db.Zones
            .AsNoTracking()
            .Where(zone => zone.RequestedLitres > 0)
            .OrderByDescending(zone => zone.Priority)
            .ToListAsync(cancellationToken);

        return rows
            .Select(zone => new WaterZone(
                zone.Id,
                zone.Name,
                zone.RequestedLitres,
                (ZonePriority)zone.Priority))
            .ToArray();
    }

    public async Task SaveAllocationsAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        db.Allocations.AddRange(allocations.Select(allocation => new AllocationRow
        {
            ZoneId = allocation.ZoneId,
            ZoneName = allocation.ZoneName,
            Litres = allocation.Litres,
            Priority = (int)allocation.Priority
        }));

        await db.SaveChangesAsync(cancellationToken);
    }
}
