package town.xmas.water;

public final class ChristmasTown {

    private final Optimizer optimizer;

    public ChristmasTown(Optimizer optimizer) {
        this.optimizer = optimizer;
    }

    public NightResult night(WaterNetwork network) {
        var proposals = optimizer.recommend(network);
        return Distribution.distribute(network.reservoirLitres(), proposals);
    }
}
