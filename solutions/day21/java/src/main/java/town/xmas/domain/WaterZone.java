package town.xmas.domain;

public record WaterZone(
    String id,
    String name,
    int requestedLitres,
    ZonePriority priority
) {}
