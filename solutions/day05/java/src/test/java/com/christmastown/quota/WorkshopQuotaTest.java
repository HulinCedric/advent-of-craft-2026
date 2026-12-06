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

    @Test
    void workshopsUnderQuotaComeOutSortedByName() {
        var result = workshopsUnderQuota(List.of(adj("Train Shop", 10), adj("Doll Shop", 20), adj("Kite Shop", 30)));

        assertEquals(List.of("Doll Shop", "Kite Shop", "Train Shop"), result);
    }

    @Test
    void adjustmentsOfTheSameWorkshopAreAddedUpReturnsIncluded() {
        var result = workshopsUnderQuota(List.of(adj("Train Shop", 30), adj("Kite Shop", 60), adj("Train Shop", 30), adj("Kite Shop", -25)));

        assertEquals(List.of("Kite Shop"), result);
    }
}
