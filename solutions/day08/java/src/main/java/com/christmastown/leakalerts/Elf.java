package com.christmastown.leakalerts;

import java.util.Set;

public record Elf(String name, int shift) {

    private static final Set<Integer> NIGHT_SHIFTS = Set.of(3, 4);

    public boolean isOnNightShift() {
        return NIGHT_SHIFTS.contains(shift);
    }
}
