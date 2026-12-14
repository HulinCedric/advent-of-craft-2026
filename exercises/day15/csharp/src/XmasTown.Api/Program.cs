using Microsoft.EntityFrameworkCore;
using XmasTown.Application;
using XmasTown.Application.Ports;
using XmasTown.Api.PrimaryAdapters;
using XmasTown.Domain;
using XmasTown.Infrastructure;
using XmasTown.Infrastructure.SecondaryAdapters;

var builder = WebApplication.CreateBuilder(args);
var connectionString = builder.Configuration.GetConnectionString("WaterTown")
    ?? "Data Source=xmas-town.db";

builder.Services.AddDbContext<WaterTownDbContext>(options => options.UseSqlite(connectionString));
builder.Services.AddScoped<IZoneRepository, SqlZoneRepository>();
builder.Services.AddScoped<IValveController, ConsoleValveController>();
builder.Services.AddScoped<IDashboardNotifier, ConsoleDashboardNotifier>();
builder.Services.AddScoped<IDistributeWater, DistributeWaterService>();

var app = builder.Build();

await using (var scope = app.Services.CreateAsyncScope())
{
    var db = scope.ServiceProvider.GetRequiredService<WaterTownDbContext>();
    await db.Database.EnsureCreatedAsync();
    if (!await db.Zones.AnyAsync())
    {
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
    }
}

app.MapDistribution();

app.Run();
