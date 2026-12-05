package town.xmas.water;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Measurement(UUID stationId, double pressure, OffsetDateTime recordedAt) {}
