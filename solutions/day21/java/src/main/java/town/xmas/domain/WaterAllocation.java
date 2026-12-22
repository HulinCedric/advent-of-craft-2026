package town.xmas.domain;

public record WaterAllocation(
    String zoneId,
    String zoneName,
    int litres,
    ZonePriority priority
) {}
