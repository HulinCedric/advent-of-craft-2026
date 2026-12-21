package town.xmas.water.simulation;

import town.xmas.water.Consumer;
import town.xmas.water.Reading;
import town.xmas.water.WaterNetwork;

import java.util.List;
import java.util.Random;

/** Winter nights in Christmas Town, the same ones every run. */
final class Nights {

    static final long WINTER_SEED = 2212L;

    private Nights() {
    }

    static WaterNetwork tonight() {
        return new WaterNetwork(10_000, List.of(
                new Reading(Consumer.HOMES, 1_500),
                new Reading(Consumer.REPAIRS, 900),
                new Reading(Consumer.FACTORY, 1_300),
                new Reading(Consumer.AI_COOLING, 2_500)));
    }

    static WaterNetwork random(Random random) {
        return new WaterNetwork(between(random, 500, 14_000), List.of(
                new Reading(Consumer.HOMES, between(random, 400, 2_200)),
                new Reading(Consumer.REPAIRS, between(random, 100, 1_200)),
                new Reading(Consumer.FACTORY, between(random, 300, 2_500)),
                new Reading(Consumer.AI_COOLING, between(random, 500, 3_000))));
    }

    private static int between(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }
}
