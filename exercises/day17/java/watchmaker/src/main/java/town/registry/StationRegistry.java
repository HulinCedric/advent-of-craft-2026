package town.registry;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import town.Station;

public final class StationRegistry {
    private static final String FILE = "/stations.tsv";
    private final Map<Station, StationProfile> profiles;

    private StationRegistry(Map<Station, StationProfile> profiles) {
        this.profiles = profiles;
    }

    public static StationRegistry load() {
        var profiles = new EnumMap<Station, StationProfile>(Station.class);
        try (InputStream in = StationRegistry.class.getResourceAsStream(FILE)) {
            if (in == null) throw new IllegalStateException("Missing " + FILE + " on the classpath");
            var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                var profile = parse(line);
                profiles.put(profile.station(), profile);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        for (Station station : Station.values()) {
            if (!profiles.containsKey(station)) throw new IllegalStateException("No profile for " + station);
        }
        return new StationRegistry(profiles);
    }

    private static StationProfile parse(String line) {
        String[] cells = line.strip().split("\\s+");
        if (cells.length != 7) throw new IllegalStateException("Expected 7 columns: " + line);
        return new StationProfile(
                Station.valueOf(cells[0]),
                Duration.ofSeconds(Long.parseLong(cells[1])),
                optional(cells[2]).map(Long::parseLong).map(Duration::ofSeconds),
                optional(cells[3]).map(Station::valueOf),
                cells[4],
                cells[5],
                Integer.parseInt(cells[6]));
    }

    private static Optional<String> optional(String cell) {
        return cell.equals("-") ? Optional.empty() : Optional.of(cell);
    }

    public StationProfile profile(Station station) {
        return profiles.get(station);
    }

    public Collection<StationProfile> all() {
        return profiles.values();
    }

    public Optional<Station> byCode(String code) {
        return profiles.values().stream()
                .filter(profile -> profile.code().equals(code))
                .map(StationProfile::station)
                .findFirst();
    }
}
