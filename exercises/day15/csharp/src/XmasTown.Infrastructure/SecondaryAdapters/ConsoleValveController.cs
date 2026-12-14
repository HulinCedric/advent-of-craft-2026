using XmasTown.Application.Ports;
using XmasTown.Domain;

namespace XmasTown.Infrastructure.SecondaryAdapters;

public sealed class ConsoleValveController : IValveController
{
    public Task ApplyAsync(
        IReadOnlyList<WaterAllocation> allocations,
        CancellationToken cancellationToken)
    {
        foreach (var allocation in allocations)
        {
            Console.WriteLine($"Vanne ouverte pour {allocation.ZoneName} : {allocation.Litres} L");
        }

        return Task.CompletedTask;
    }
}
