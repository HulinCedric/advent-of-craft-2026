# Workshop Water Ration (C#)

Requires the .NET 10 SDK. Open `Water.slnx` in your IDE, or work from this folder:

```bash
dotnet test --filter RationCalculatorTests   # your unit tests
dotnet test --filter WhipAcceptanceTests     # the judge, inside the test project
./acceptance.sh                              # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                         # one elf and the workshop's stock in litres
```

| What | Where |
|------|-------|
| The ration calculator (`RationCalculator.DailyRationLitres`) | `src/Water/RationCalculator.cs` |
| Your unit tests | `tests/Water.Tests/RationCalculatorTests.cs` |
| The judge: do not edit it | `tests/Water.Tests/WhipAcceptanceTests.cs` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
