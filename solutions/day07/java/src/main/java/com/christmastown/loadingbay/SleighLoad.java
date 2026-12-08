package com.christmastown.loadingbay;

import java.util.List;

public class SleighLoad {

    static final double LIMIT_PER_REINDEER_KG = 100;

    static double totalWeight(List<Gift> gifts) {
        return gifts.stream().mapToDouble(Gift::kg).sum();
    }

    static boolean isOverloaded(double totalKg, int reindeerCount) {
        return totalKg > LIMIT_PER_REINDEER_KG * reindeerCount;
    }

    static void printLoad(List<Gift> gifts, int reindeerCount) {
        gifts.forEach(g -> System.out.println(g.name() + " " + g.kg() + "kg"));
        
        double total = totalWeight(gifts);

        String verdict = isOverloaded(total, reindeerCount) ? "OVERLOAD" : "OK " + total;

        System.out.println(verdict);
    }
}
