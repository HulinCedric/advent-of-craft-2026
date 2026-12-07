package com.christmastown.water;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Locale;

/** Usage: ration &lt;elf name&gt; &lt;workshop stock in litres&gt;. Prints the ration, or a line starting with ERROR. */
public final class RationCli {

    private RationCli() {
    }

    public static int run(String[] args, PrintStream out) throws IOException {
        if (args.length != 2) {
            return fail(out, "usage: ration <elf name> <workshop stock in litres>");
        }
        Roster roster = Roster.load(Path.of("data"));
        var elf = roster.findElf(args[0]);
        if (elf.isEmpty()) {
            return fail(out, "unknown elf " + args[0]);
        }
        try {
            var workshop = roster.workshopOf(elf.get());
            var tank = new Tank(workshop.capacityLitres(), Integer.parseInt(args[1]));
            double ration = new RationCalculator().dailyRationLitres(elf.get(), workshop, tank);
            out.print(String.format(Locale.ROOT, "%.1f", ration) + "\n");
            return 0;
        } catch (IllegalArgumentException e) {
            return fail(out, e.getMessage());
        }
    }

    private static int fail(PrintStream out, String message) {
        out.print("ERROR: " + message + "\n");
        return 1;
    }
}
