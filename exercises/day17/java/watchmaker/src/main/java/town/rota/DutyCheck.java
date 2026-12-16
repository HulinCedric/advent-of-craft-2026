package town.rota;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public final class DutyCheck {
    private final Rota rota;
    private final List<String> remarks = new ArrayList<>();

    public DutyCheck(Rota rota) {
        this.rota = rota;
    }

    public void signedIn(Instant at, String clerk) {
        rota.plannedAt(at)
                .filter(planned -> !planned.equals(clerk))
                .ifPresent(planned -> remarks.add(at + " " + clerk + " took the desk, rota says " + planned));
    }

    public void leftDesk(Instant at) {
        rota.plannedAt(at).ifPresent(planned -> remarks.add(at + " desk empty, rota says " + planned));
    }

    public List<String> remarks() {
        return List.copyOf(remarks);
    }
}
