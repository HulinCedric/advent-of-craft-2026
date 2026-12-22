using Microsoft.EntityFrameworkCore;
using XmasTown.Dashboard.Adapters;
using XmasTown.WaterDistribution.Application;
using XmasTown.WaterDistribution.Application.PrimaryPorts;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;
using XmasTown.WaterDistribution.Interface;
using XmasTown.WaterDistribution.Persistence;
using XmasTown.WaterDistribution.ValveHandler;

var builder = WebApplication.CreateBuilder(args);
var connectionString = builder.Configuration.GetConnectionString("WaterTown")
    ?? "Data Source=xmas-town.db";

builder.Services.AddDbContext<WaterTownDbContext>(options => options.UseSqlite(connectionString));
builder.Services.AddScoped<IZoneRepository, SqlZoneRepository>();
builder.Services.AddScoped<IAllocationRepository, SqlAllocationRepository>();
builder.Services.AddScoped<IValveController, ConsoleValveHandler>();
builder.Services.AddScoped<IDashboardNotifier>(_ => new ConsoleDashboardNotifier(Console.Out));
builder.Services.AddScoped<IDistributeWater, DistributeWaterService>();
builder.Services.AddOpenApi();

var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.MapOpenApi();
    app.UseSwaggerUI(options => options.SwaggerEndpoint("/openapi/v1.json", "XmasTown"));
}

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
