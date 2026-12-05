# Workshop Water Ration (Scala)

Requires JDK 21+ and sbt. Open this folder in your IDE (it is an sbt project), or work from it:

```bash
sbt "testOnly RationCalculatorTests"   # your unit tests
sbt "testOnly WhipAcceptanceTests"     # the judge, inside the test project
./acceptance.sh                        # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                   # one elf and the workshop's stock in litres (after ./build.sh)
```

The first build downloads sbt and the dependencies, so it can take a few minutes.

| What | Where |
|------|-------|
| The ration calculator (`RationCalculator.dailyRationLitres`) | `src/main/scala/RationCalculator.scala` |
| Your unit tests | `src/test/scala/RationCalculatorTests.scala` |
| The judge: do not edit it | `src/test/scala/WhipAcceptanceTests.scala` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
