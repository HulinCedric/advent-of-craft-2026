package com.christmastown.quota;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class WorkshopQuota {

    private static final int QUOTA = 50;

    private WorkshopQuota() {}

    public static List<String> workshopsUnderQuota(List<Adjustment> adjustments) {
        Map<String, Integer> totals = new HashMap<>();
        for (Adjustment a : adjustments)
            totals.merge(a.workshop(), a.units(), Integer::sum);
        return totals.entrySet().stream()
                .filter(e -> e.getValue() < QUOTA)
                .map(Map.Entry::getKey)
                .sorted()
                .toList();
    }
}
