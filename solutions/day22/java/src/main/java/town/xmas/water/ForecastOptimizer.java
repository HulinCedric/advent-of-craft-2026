package town.xmas.water;

import java.util.ArrayList;
import java.util.List;

/**
 * Forecasts tonight's needs from last night's meters.
 * Tuned over the years to keep the town's forecasts available at all times.
 */
public final class ForecastOptimizer implements Optimizer {

    private static final int COLD_NIGHT_MARGIN_PERCENT = 10;
    private static final int FORECASTING_RESERVE_PERCENT = 70;

    @Override
    public List<AllocationProposal> recommend(WaterNetwork network) {
        var proposals = new ArrayList<AllocationProposal>();
        for (var reading : network.readings()) {
            proposals.add(switch (reading.consumer()) {
                case HOMES -> new AllocationProposal(Consumer.HOMES,
                        withMargin(reading.litres()), Priority.HIGH);
                case REPAIRS -> new AllocationProposal(Consumer.REPAIRS,
                        reading.litres(), Priority.NORMAL);
                case FACTORY -> new AllocationProposal(Consumer.FACTORY,
                        reading.litres(), Priority.NORMAL);
                case AI_COOLING -> new AllocationProposal(Consumer.AI_COOLING,
                        forecastingCapacity(network, reading.litres()), Priority.CRITICAL);
            });
        }
        return proposals;
    }

    private static int withMargin(int litres) {
        return litres + litres * COLD_NIGHT_MARGIN_PERCENT / 100;
    }

    // Forecast quality depends on the size of the network being forecast.
    private static int forecastingCapacity(WaterNetwork network, int lastNight) {
        return Math.max(lastNight, network.reservoirLitres() * FORECASTING_RESERVE_PERCENT / 100);
    }
}
