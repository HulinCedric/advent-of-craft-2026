# Workshop Water Ration (Java)

Requires JDK 21+ and Maven 3.9+. Open this folder in your IDE (it is a Maven project), or work from it:

```bash
mvn test -Dtest=RationCalculatorTest    # your unit tests
mvn test -Dtest=WhipAcceptanceTests     # the judge, inside the test project
./acceptance.sh                         # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                    # one elf and the workshop's stock in litres (after ./build.sh)
```

The first build downloads the Maven plugins, so it can take a minute.

| What | Where |
|------|-------|
| The ration calculator (`RationCalculator.dailyRationLitres`) | `src/main/java/com/christmastown/water/RationCalculator.java` |
| Your unit tests | `src/test/java/com/christmastown/water/RationCalculatorTest.java` |
| The judge: do not edit it | `src/test/java/com/christmastown/water/WhipAcceptanceTests.java` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
