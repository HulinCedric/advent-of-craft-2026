using Microsoft.Data.Sqlite;
using Microsoft.EntityFrameworkCore;
using XmasTown.Application;
using XmasTown.Application.Ports;
using XmasTown.Domain;
using XmasTown.Infrastructure;
using XmasTown.Infrastructure.SecondaryAdapters;

namespace XmasTown.Tests;

public sealed class DistributionFlowTests
{
    [Fact]
    public async Task Allocates_water_and_notifies_the_dashboard()
    {
        await using var connection = new SqliteConnection("Data Source=:memory:");
        await connection.OpenAsync();
        var options = new DbContextOptionsBuilder<WaterTownDbContext>()
            .UseSqlite(connection)
            .Options;
        await using var db = new WaterTownDbContext(options);
        await db.Database.EnsureCreatedAsync();

        db.Zones.AddRange(
            new ZoneRow
            {
                Id = "decorations",
                Name = "Atelier de décorations",
                RequestedLitres = 40,
                Priority = (int)ZonePriority.NonEssential
            },
            new ZoneRow
            {
                Id = "network-repair",
                Name = "Atelier de réparation du réseau",
                RequestedLitres = 20,
                Priority = (int)ZonePriority.RepairWorkshop
            });
        await db.SaveChangesAsync();

        var valves = new ValveControllerDouble();
        var dashboard = new DashboardDouble();
        var useCase = new DistributeWaterService(
            new SqlZoneRepository(db),
            valves,
            dashboard);

        var allocations = await useCase.ExecuteAsync(
            new DistributionRequest(30),
            CancellationToken.None);

        Assert.Collection(
            allocations,
            allocation =>
            {
                Assert.Equal("network-repair", allocation.ZoneId);
                Assert.Equal(20, allocation.Litres);
            },
            allocation =>
            {
                Assert.Equal("decorations", allocation.ZoneId);
                Assert.Equal(10, allocation.Litres);
            });
        Assert.Equal(allocations, valves.Applied);
        Assert.Equal(allocations, dashboard.Notified);
        Assert.Equal(2, await db.Allocations.CountAsync());
    }

    private sealed class ValveControllerDouble : IValveController
    {
        public IReadOnlyList<WaterAllocation> Applied { get; private set; } = [];

        public Task ApplyAsync(
            IReadOnlyList<WaterAllocation> allocations,
            CancellationToken cancellationToken)
        {
            Applied = allocations;
            return Task.CompletedTask;
        }
    }

    private sealed class DashboardDouble : IDashboardNotifier
    {
        public IReadOnlyList<WaterAllocation> Notified { get; private set; } = [];

        public Task NotifyAsync(
            IReadOnlyList<WaterAllocation> allocations,
            CancellationToken cancellationToken)
        {
            Notified = allocations;
            return Task.CompletedTask;
        }
    }
}
