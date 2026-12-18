package town.bell;

import java.time.Instant;
import town.Station;
import town.desk.Roster;
import town.history.Alarm;
import town.history.Escalation;
import town.history.Level;
import town.registry.Settings;
import town.registry.StationRegistry;

public final class BellTower {
    public static final String CALLSIGN = "BELL";
    private final Roster roster;
    private final Escalation escalation;
    private final StationRegistry registry;
    private final String tower;
    private final int rounds;

    public BellTower(Roster roster, Escalation escalation, StationRegistry registry, Settings settings) {
        this.roster = roster;
        this.escalation = escalation;
        this.registry = registry;
        this.tower = settings.text("bell.tower");
        this.rounds = settings.number("bell.rounds");
    }

    public boolean rings(Alarm alarm, Instant at) {
        if (alarm.level() != Level.RED) return false;
        return roster.deskEmpty() || escalation.due(alarm, at);
    }

    public Peal pealFor(Station station) {
        return new Peal(tower, registry.profile(station).peal(), rounds);
    }
}
