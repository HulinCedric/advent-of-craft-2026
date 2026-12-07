package com.christmastown.water;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Computes the daily water ration of an elf, in litres (WATER-214). */
public final class RationCalculator {
    private static final BigDecimal CRAFTSPERSON_BASE = new BigDecimal("3.0");
    private static final BigDecimal APPRENTICE_BASE = new BigDecimal("2.0");
    private static final BigDecimal NIGHT_SHIFT_FACTOR = new BigDecimal("1.5");
    private static final BigDecimal LOW_STOCK_RATIO = new BigDecimal("0.30");
    private static final BigDecimal SURVIVAL_FLOOR_LITRES = new BigDecimal("1.5");

    public double dailyRationLitres(Elf elf, Workshop workshop, Tank tank) {
        BigDecimal ration = baseRation(elf);
        if (!isExemptFromCuts(workshop)) {
            ration = reducedForLowStock(ration, tank);
        }
        return ration.max(SURVIVAL_FLOOR_LITRES).setScale(1, RoundingMode.DOWN).doubleValue();
    }

    private BigDecimal baseRation(Elf elf) {
        BigDecimal base = elf.role() == Role.APPRENTICE ? APPRENTICE_BASE : CRAFTSPERSON_BASE;
        return elf.shift() == Shift.NIGHT ? base.multiply(NIGHT_SHIFT_FACTOR) : base;
    }

    private static boolean isExemptFromCuts(Workshop workshop) {
        return workshop.kind() == WorkshopKind.FORGE;
    }

    private BigDecimal reducedForLowStock(BigDecimal ration, Tank tank) {
        BigDecimal threshold = tank.litresAt(LOW_STOCK_RATIO);
        BigDecimal stock = BigDecimal.valueOf(tank.stockLitres());
        if (stock.compareTo(threshold) >= 0) {
            return ration;
        }
        return ration.multiply(stock).divide(threshold, 6, RoundingMode.DOWN);
    }
}
