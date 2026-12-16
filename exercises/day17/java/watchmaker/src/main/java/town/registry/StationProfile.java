package town.registry;

import java.time.Duration;
import java.util.Optional;
import town.Station;

public record StationProfile(Station station, Duration intake, Optional<Duration> hold,
                             Optional<Station> feeds, String code, String peal, int since) {
}
