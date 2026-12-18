package town.rota;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Rota {
    private final List<RotaLine> lines;

    private Rota(List<RotaLine> lines) {
        this.lines = List.copyOf(lines);
    }

    public static Rota load(String resource) {
        var lines = new ArrayList<RotaLine>();
        try (InputStream in = Rota.class.getResourceAsStream(resource)) {
            if (in == null) return new Rota(lines);
            var reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] cells = line.strip().split("\\s+");
                lines.add(new RotaLine(LocalTime.parse(cells[0]), LocalTime.parse(cells[1]), cells[2]));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new Rota(lines);
    }

    public Optional<String> plannedAt(Instant at) {
        LocalTime time = at.atOffset(ZoneOffset.UTC).toLocalTime();
        return lines.stream().filter(line -> line.covers(time)).map(RotaLine::clerk).findFirst();
    }
}
