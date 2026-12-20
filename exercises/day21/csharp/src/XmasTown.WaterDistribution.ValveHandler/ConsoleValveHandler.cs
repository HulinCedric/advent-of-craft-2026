using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Domain.SecondaryPorts;

namespace XmasTown.WaterDistribution.ValveHandler;

public sealed class ConsoleValveHandler : IValveController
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
