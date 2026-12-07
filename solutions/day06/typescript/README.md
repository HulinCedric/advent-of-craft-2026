# Workshop Water Ration (TypeScript)

Requires Node.js 22+ and npm. Run `npm install` once, then open this folder in your IDE, or work from it:

```bash
npx vitest run test/rationCalculator.test.ts    # your unit tests
npx vitest run test/whipAcceptanceTests.test.ts # the judge, inside the test project
./acceptance.sh                                 # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                            # one elf and the workshop's stock in litres (after ./build.sh)
```

| What | Where |
|------|-------|
| The ration calculator (`dailyRationLitres`) | `src/rationCalculator.ts` |
| Your unit tests | `test/rationCalculator.test.ts` |
| The judge: do not edit it | `test/whipAcceptanceTests.test.ts` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
