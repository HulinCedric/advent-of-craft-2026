package com.christmastown.quota;

import java.util.ArrayList;
import java.util.List;

public final class WorkshopQuota {

    private WorkshopQuota() {}

    public static List<String> workshopsUnderQuota(List<Adjustment> adjustments) {
        List<String> under = new ArrayList<>();
        for (Adjustment a : adjustments)
            if (a.units() < 50) under.add(a.workshop());
        return under;
    }
}
