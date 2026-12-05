package town.xmas.water;

import java.time.OffsetDateTime;

public record StationHealth(String stationName, double pressure, OffsetDateTime recordedAt) {}
