package com.christmastown.loadingbay;

import java.util.List;

public class SleighLoad {

    static void printLoad(List<Gift> gifts) {
        double total = 0;
        for (Gift g : gifts) {
            total += g.kg();
            System.out.println(g.name() + " " + g.kg() + "kg");
        }
        if (total > 500) {
            System.out.println("OVERLOAD");
        } else {
            System.out.println("OK " + total);
        }
    }
}
