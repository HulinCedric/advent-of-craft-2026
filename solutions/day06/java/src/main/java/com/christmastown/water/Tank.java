package com.christmastown.water;

import java.math.BigDecimal;

public record Tank(int capacityLitres, int stockLitres) {
    public Tank {
        if (stockLitres < 0) {
            throw new IllegalArgumentException("stock must not be negative: " + stockLitres);
        }
    }

    BigDecimal litresAt(BigDecimal share) {
        return share.multiply(BigDecimal.valueOf(capacityLitres));
    }
}
