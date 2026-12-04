package com.christmastown.quota;

import static com.christmastown.quota.WorkshopQuota.workshopsUnderQuota;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class WorkshopQuotaTest {

    private static Adjustment adj(String workshop, int units) {
        return new Adjustment(workshop, units);
    }

    @Test
    void aWorkshopThatProducedLessThanFiftyUnitsIsUnderQuota() {
        assertEquals(List.of("Doll Shop"), workshopsUnderQuota(List.of(adj("Doll Shop", 30))));
    }

    @Test
    void aWorkshopThatProducedFiftyUnitsIsNotUnderQuota() {
        assertEquals(List.of(), workshopsUnderQuota(List.of(adj("Doll Shop", 50))));
    }

    // TODO: scenario - workshops under quota come out sorted by name: Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
    // TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
}
