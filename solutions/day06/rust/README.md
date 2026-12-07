# Workshop Water Ration (Rust)

Requires Rust 1.85+ with Cargo and a working native linker. Open this folder in your IDE, or work from it:

```bash
cargo test --bin workshop-water               # your unit tests (in src/ration_calculator.rs)
cargo test --test whip_acceptance_tests       # the judge, inside the test project
./acceptance.sh                               # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                          # one elf and the workshop's stock in litres (after ./build.sh)
```

| What | Where |
|------|-------|
| The ration calculator (`daily_ration_litres`) | `src/ration_calculator.rs` |
| Your unit tests | the `tests` module at the bottom of `src/ration_calculator.rs` |
| The judge: do not edit it | `tests/whip_acceptance_tests.rs` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
