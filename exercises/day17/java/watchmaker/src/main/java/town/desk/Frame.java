package town.desk;

import java.time.Instant;
import java.util.List;

public record Frame(Instant paintedAt, List<Tile> tiles) {
    static Frame blank() {
        return new Frame(Instant.MIN, List.of());
    }
}
