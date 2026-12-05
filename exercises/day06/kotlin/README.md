# Workshop Water Ration (Kotlin)

Requires JDK 21+ (the Gradle wrapper is included). Open this folder in your IDE (it is a Gradle project), or work
from it:

```bash
./gradlew test --tests RationCalculatorTest    # your unit tests
./gradlew test --tests WhipAcceptanceTests     # the judge, inside the test project
./acceptance.sh                                # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                           # one elf and the workshop's stock in litres (after ./build.sh)
```

On Windows without Bash, use `gradlew.bat` instead of `./gradlew`. The first build downloads Gradle and the
dependencies, so it can take a minute.

| What | Where |
|------|-------|
| The ration calculator (`dailyRationLitres`) | `src/main/kotlin/RationCalculator.kt` |
| Your unit tests | `src/test/kotlin/RationCalculatorTest.kt` |
| The judge: do not edit it | `src/test/kotlin/WhipAcceptanceTests.kt` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
