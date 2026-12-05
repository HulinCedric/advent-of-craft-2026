# Workshop Water Ration (Python)

Requires Python 3.10+ and [uv](https://docs.astral.sh/uv/) (or `pip install pytest`, then `python -m pytest` instead
of `uv run pytest`). Open this folder in your IDE, or work from it:

```bash
uv run pytest tests/test_ration_calculator.py   # your unit tests
uv run pytest tests/test_whip_acceptance.py     # the judge, inside the test project
./acceptance.sh                                 # the same judge in Bash (Git Bash or WSL on Windows)
./ration.sh Pip 1800                            # one elf and the workshop's stock in litres
```

| What | Where |
|------|-------|
| The ration calculator (`daily_ration_litres`) | `ration_calculator.py` |
| Your unit tests | `tests/test_ration_calculator.py` |
| The judge: do not edit it | `tests/test_whip_acceptance.py` and `acceptance.sh` (same scenarios) |
| The elves and the workshops | `data/*.csv` |

The emails come with the challenge brief.
