using Microsoft.EntityFrameworkCore;

namespace XmasTown.WaterDistribution.Persistence;

public sealed class WaterTownDbContext(DbContextOptions<WaterTownDbContext> options)
    : DbContext(options)
{
    public DbSet<ZoneRow> Zones => Set<ZoneRow>();
    public DbSet<AllocationRow> Allocations => Set<AllocationRow>();
}

public sealed class ZoneRow
{
    public string Id { get; set; } = "";
    public string Name { get; set; } = "";
    public int RequestedLitres { get; set; }
    public int Priority { get; set; }
}

public sealed class AllocationRow
{
    public int Id { get; set; }
    public string ZoneId { get; set; } = "";
    public string ZoneName { get; set; } = "";
    public int Litres { get; set; }
    public int Priority { get; set; }
}
