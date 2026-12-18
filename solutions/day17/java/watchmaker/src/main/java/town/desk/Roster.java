package town.desk;

import java.util.Optional;

public final class Roster {
    private String clerk;

    public void handOverTo(String name) {
        clerk = name;
    }

    public void standDown() {
        clerk = null;
    }

    public Optional<String> clerk() {
        return Optional.ofNullable(clerk);
    }

    public boolean deskEmpty() {
        return clerk == null;
    }
}
