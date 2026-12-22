package com.christmastown.postoffice;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

final class Register {

    private final List<Child> children;
    private final RunFolder run;

    private Register(List<Child> children, RunFolder run) {
        this.children = children;
        this.run = run;
    }

    static Register load(Path file, RunFolder run) {
        List<Child> children = Csv.rows(file).stream()
                .map(r -> new Child(r[0], r[1], Integer.parseInt(r[2]), r[3]))
                .toList();
        return new Register(children, run);
    }

    Optional<Child> find(String name, Optional<String> town) {
        return children.stream()
                .filter(child -> Names.same(child.name(), name))
                .filter(child -> town.map(t -> Names.same(child.town(), t)).orElse(true))
                .findFirst();
    }

    int lookup(String name, Optional<String> town, PrintStream out, PrintStream err) {
        Optional<Child> found = find(name, town);
        if (found.isEmpty()) {
            err.println("Not in the Register: " + name + town.map(t -> " (" + t + ")").orElse(""));
            return 3;
        }
        Child child = found.get();
        Path receipt = run.writeReceipt(child);
        out.println(child.name() + " (" + child.town() + ", " + child.age() + "): " + child.status());
        out.println("receipt: " + run.relative(receipt));
        return 0;
    }
}
