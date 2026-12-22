package town.xmas.domain;

public enum ZonePriority {
    NonEssential(0),
    RepairWorkshop(1);

    private final int value;

    ZonePriority(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }

    public static ZonePriority fromValue(int value) {
        return value == RepairWorkshop.value ? RepairWorkshop : NonEssential;
    }
}
