package town.xmas.dashboard.domain;

public record ZoneSupply(
    String zone,
    int litres,
    String priority
) {}
