package town.desk;

import town.Station;
import town.history.Level;

public record Tile(Station station, Level level, String recipient) {
    public String label() {
        return level + "@" + recipient;
    }
}
