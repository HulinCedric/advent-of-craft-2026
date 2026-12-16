package town.desk;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import town.bell.BellTower;
import town.history.Alarm;
import town.history.IncidentBook;

public final class Board {
    private final IncidentBook book;
    private final Roster roster;
    private final Suppression suppression;
    private final BellTower bell;

    public Board(IncidentBook book, Roster roster, Suppression suppression, BellTower bell) {
        this.book = book;
        this.roster = roster;
        this.suppression = suppression;
        this.bell = bell;
    }

    List<Tile> paint(Instant at) {
        return book.open().stream()
                .filter(alarm -> !alarm.isSigned(at))
                .filter(alarm -> !suppression.hides(alarm, at))
                .sorted(Comparator.comparing(Alarm::openedAt))
                .flatMap(alarm -> recipient(alarm, at)
                        .map(name -> new Tile(alarm.station(), alarm.level(), name)).stream())
                .toList();
    }

    private Optional<String> recipient(Alarm alarm, Instant at) {
        if (bell.rings(alarm, at)) return Optional.of(BellTower.CALLSIGN);
        return roster.clerk();
    }
}
