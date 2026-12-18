package town.dispatch;

import java.time.Instant;

@FunctionalInterface
public interface Command {
    void run(Instant at, String operand);
}
