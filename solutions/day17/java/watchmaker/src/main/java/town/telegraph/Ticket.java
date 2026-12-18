package town.telegraph;

import java.time.Instant;

public record Ticket(String line, String code, String level, Instant at) {
    public String punch() {
        return line + "/" + code + "/" + level.charAt(0) + "/" + at.getEpochSecond();
    }
}
