package com.christmastown.postoffice;

import java.io.PrintStream;

final class Slips {

    private final RunFolder run;
    private final Catalog catalog;

    Slips(RunFolder run, Catalog catalog) {
        this.run = run;
        this.catalog = catalog;
    }

    int stamp(String child, String town, String gift, String workshop, PrintStream out, PrintStream err) {
        String toy = catalog.canonical(gift);
        String price = catalog.find(toy).map(t -> t.price() + " snow-coins").orElse("price unknown");

        run.write(run.slips(), Names.key(child, town), """
                child=%s
                town=%s
                gift=%s
                workshop=%s
                """.formatted(child, town, toy, workshop));

        out.println("Stamped: " + toy + " for " + child + " (" + town + "), built by " + workshop + ". " + price + ".");
        return 0;
    }
}
