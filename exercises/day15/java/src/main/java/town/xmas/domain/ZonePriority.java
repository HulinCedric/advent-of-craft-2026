package town.xmas.domain;

public enum ZonePriority {
    NON_ESSENTIAL(0),
    REPAIR_WORKSHOP(1);

    private final int value;

    ZonePriority(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static ZonePriority fromValue(int value) {
        return value == REPAIR_WORKSHOP.value ? REPAIR_WORKSHOP : NON_ESSENTIAL;
    }
}
