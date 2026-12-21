# Java

Prerequisites:
- JDK 21+
- Maven 3.9+

From this folder:

```bash
mvn test                      # example tests and properties (jqwik)
mvn -q compile exec:java      # tonight's network, then 10,000 simulated winter nights
mvn -q compile exec:java -Dexec.args="100000"   # a longer winter
```

One test class: `mvn test -Dtest=WaterAgreementProperties`.

- Your properties go in `src/test/java/town/xmas/water/WaterAgreementProperties.java`. The generators (`reservoirs`,
  `proposals`, `networks`) are ready; use them with `@ForAll("proposals")`.
- When a property fails, jqwik prints a **Shrunk Sample**: the smallest input it found that still breaks the rule. Start
  from that one. The next run replays that same case first, under a plain **Sample** heading, until the
  property passes.
- Keep the signatures of `Distribution.distribute(int, List<AllocationProposal>)` and `ChristmasTown.night(WaterNetwork)`:
  the simulator calls them. The simulator itself (`simulation/`) is not part of the exercise.
- jqwik documentation: https://jqwik.net/docs/current/user-guide.html
