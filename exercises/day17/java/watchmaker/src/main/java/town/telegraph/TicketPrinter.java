package town.telegraph;

import java.util.ArrayList;
import java.util.List;

public final class TicketPrinter {
    private final List<String> tape = new ArrayList<>();

    void print(Ticket ticket) {
        tape.add(ticket.punch());
    }

    public List<String> tape() {
        return List.copyOf(tape);
    }
}
