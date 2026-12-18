package town.dispatch;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class Switchboard {
    private final Map<String, Command> lines = new LinkedHashMap<>();

    public Switchboard on(String name, Command command) {
        if (lines.putIfAbsent(name, command) != null) {
            throw new IllegalStateException("Two commands named " + name);
        }
        return this;
    }

    public void route(Instant at, String name, String operand) {
        var command = lines.get(name);
        if (command == null) throw new IllegalArgumentException("Unknown command " + name + ", expected one of " + names());
        command.run(at, operand);
    }

    public Set<String> names() {
        return lines.keySet();
    }
}
