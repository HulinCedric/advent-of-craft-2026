package town;

import java.util.List;

public record TownSystem(String id, String name, String status) {

    public static final List<TownSystem> ALL = List.of(
            new TownSystem("frost-reservoir", "Frost Reservoir", "restored"),
            new TownSystem("payroll", "Payroll", "restored"),
            new TownSystem("control-center", "Control Center", "in-progress"),
            new TownSystem("water-network", "Water network", "in-progress"),
            new TownSystem("factory", "Factory", "in-progress"),
            new TownSystem("sleigh-dispatch", "Sleigh dispatch", "in-progress"));
}
