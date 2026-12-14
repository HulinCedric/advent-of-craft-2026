using XmasTown.Application.Ports;
using XmasTown.Domain;

namespace XmasTown.Infrastructure.SecondaryAdapters;

public sealed class ConsoleDashboardNotifier : IDashboardNotifier
{
    public Task NotifyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        Console.WriteLine($"Tableau de bord mis à jour : {allocations.Count} zones alimentées.");
        return Task.CompletedTask;
    }
}
