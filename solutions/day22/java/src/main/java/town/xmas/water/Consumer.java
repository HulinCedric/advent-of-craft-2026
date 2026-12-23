package town.xmas.water;

public enum Consumer {
    HOMES("Homes", Need.ESSENTIAL),
    REPAIRS("Repair workshop", Need.ESSENTIAL),
    FACTORY("Toy factory", Need.DISCRETIONARY),
    AI_COOLING("AI cooling", Need.DISCRETIONARY);

    private final String label;
    private final Need need;

    Consumer(String label, Need need) {
        this.label = label;
        this.need = need;
    }

    public String label() {
        return label;
    }

    public Need need() {
        return need;
    }
}
