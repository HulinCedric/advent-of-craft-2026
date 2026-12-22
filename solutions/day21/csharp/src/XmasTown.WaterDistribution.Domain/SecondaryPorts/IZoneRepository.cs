namespace XmasTown.WaterDistribution.Domain.SecondaryPorts;

public interface IZoneRepository
{
    Task<IReadOnlyList<WaterZone>> ListZonesAsync(
        CancellationToken cancellationToken);
}
