package com.christmastown.water;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

/** Reads the workshops and the elves from the CSV files of the data folder. */
public final class Roster {
    private final List<Workshop> workshops;
    private final List<Elf> elves;

    private Roster(List<Workshop> workshops, List<Elf> elves) {
        this.workshops = workshops;
        this.elves = elves;
    }

    public static Roster load(Path dataFolder) throws IOException {
        List<Workshop> workshops = Files.readAllLines(dataFolder.resolve("workshops.csv")).stream()
                .skip(1)
                .map(line -> line.split(","))
                .map(c -> new Workshop(c[0], WorkshopKind.valueOf(c[1]), Integer.parseInt(c[2])))
                .toList();
        List<Elf> elves = Files.readAllLines(dataFolder.resolve("elves.csv")).stream()
                .skip(1)
                .map(line -> line.split(","))
                .map(c -> new Elf(c[0], c[1], Role.valueOf(c[2]), Shift.valueOf(c[3])))
                .toList();
        return new Roster(workshops, elves);
    }

    public Optional<Elf> findElf(String name) {
        return elves.stream().filter(e -> e.name().equalsIgnoreCase(name)).findFirst();
    }

    public Workshop workshopOf(Elf elf) {
        return workshops.stream()
                .filter(w -> w.name().equals(elf.workshop()))
                .findFirst()
                .orElseThrow();
    }
}
