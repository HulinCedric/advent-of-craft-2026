"""The Frost Golem: Alberon's simulation of the frost map. One move = one refactoring, played from this folder:

    uv run golem.py look                 look at the golem's size, between two moves
    uv run golem.py play 30              play your move, with your call (the size it will leave, here 30)
    uv run golem.py play 30 what you did the same, saying what you did (optional, for git log)
    uv run golem.py restart              new game: the starting code, three lives

The golem's size is the total cognitive complexity of the code in frost_map, measured by complexipy. A function at 6
or more is a frost shard. The golem is back to its normal size when no shard is left. Playing a move runs the tests.
Green: the move is kept (committed, with what it does in the message). Red, or code that does not load: the simulated
Great Frost cracks, the move is undone and you lose a life (the crack is kept in .golem, not in git). Nothing real is
touched: a maintenance crew takes the moves on site afterwards.

Standard library only: it runs pytest and complexipy with the interpreter that runs it (uv run puts them there).
"""

import os
import re
import shutil
import subprocess
import sys
from dataclasses import dataclass
from pathlib import Path

SHARD = 6
LIVES = 3
BAR_WIDTH = 25

STATE = Path(".golem")
CRACK = "crack."
CODE = ["frost_map", "tests"]
MEASURED = "frost_map"

FANCY = (sys.stdout.encoding or "").lower().replace("-", "").startswith("utf")

SCORE = re.compile(r"^(?P<file>.+):(?P<line>\d+) (?P<function>\S+) (?P<score>\d+)$")

State = dict[str, str]


@dataclass
class Run:
    exit: int
    out: str

    @property
    def ok(self) -> bool:
        return self.exit == 0


@dataclass
class FunctionSize:
    function: str
    size: int

    @property
    def is_shard(self) -> bool:
        return self.size >= SHARD


@dataclass
class Field:
    size: int
    functions: list[FunctionSize]

    @property
    def normal(self) -> bool:
        return not any(function.is_shard for function in self.functions)


def main(args: list[str]) -> None:
    if not args:
        usage()
        return
    if not Path("pyproject.toml").exists() or not Path(MEASURED).is_dir():
        say(f"Run me from the exercise folder (the one with pyproject.toml): uv run golem.py {' '.join(args)}")
        return
    if complexipy() is None or not has_pytest():
        say("The tools are missing. With uv: uv run golem.py ... (uv installs them).")
        say("Without uv: pip install pytest complexipy, then python golem.py ...")
        return
    if not git_is_ready():
        return
    state = load_state()
    if args == ["look"]:
        look(state)
    elif args == ["restart"]:
        restart(state)
    elif len(args) >= 2 and args[0] == "play" and parse_call(args[1]) is not None:
        play(state, parse_call(args[1]), describe(args[2:]))
    else:
        usage()


# ---------------------------------------------------------------- the three commands

def look(state: State) -> None:
    if move_in_progress():
        say("You have a move in progress: the golem only shows its size between two moves.")
        say("Make your call and play it (uv run golem.py play <size>), or undo it (git restore frost_map tests).")
        return
    say("Alberon's simulation. You look at the golem...")
    loads = python("-m", "compileall", "-q", MEASURED)
    if not loads.ok:
        say("The code does not load. Check your clone, or start a new game: uv run golem.py restart")
        print_errors(loads)
        return
    field = read_field()
    remember(state, field)
    show(field, state, None)
    if field.normal:
        say(f"     The golem is back to its normal size: no function is at {SHARD} or more.")
    save_state(state)


def play(state: State, call: int, what: str) -> None:
    lives = int_of(state, "lives")
    if lives == 0:
        say("Game over: the simulated Great Frost is broken. 'uv run golem.py restart' starts a new game.")
        return
    if not move_in_progress():
        say("Nothing has changed in frost_map/ or tests/ since your last move. Make a move first.")
        return
    moves = int_of(state, "moves") + 1
    state["moves"] = str(moves)
    say(f"Move {moves}, your call: {call}...")

    tests = python("-m", "pytest", "-q", "-rfE", "--no-header", "-p", "no:cacheprovider")
    if not tests.ok:
        revert()
        lives -= 1
        state["lives"] = str(lives)
        state[f"{CRACK}{moves}"] = what or "(not described)"
        say("CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.")
        print_errors(tests)
        show_last(state)
        if lives == 0:
            say("")
            say("GAME OVER. The simulated Great Frost is broken. Good thing it was a simulation.")
            say("Your moves are in 'git log' if you want to look back.")
            show_cracks(state)
            say("'uv run golem.py restart' starts a new game: the starting code, three lives.")
        save_state(state)
        return

    commit(f"frost golem: move {moves} (call {call})" + (f": {what}" if what else ""))
    field = read_field()
    before = int_of(state, "lastSize") if "lastSize" in state else None
    remember(state, field)
    show(field, state, before)
    judge_call(state, call, before, field.size)
    if field.normal:
        celebrate(state)
    save_state(state)


def restart(state: State) -> None:
    start = state["start"]
    revert()
    for added in lines(git("diff", "--name-only", "--diff-filter=A", start, "HEAD", "--", *CODE).out):
        Path(git_root(), added).unlink(missing_ok=True)
    git("checkout", "-q", start, "--", *CODE)
    if move_in_progress():
        commit("frost golem: new game")
    state.update({"lives": str(LIVES), "moves": "0", "perfect": "0"})
    for key in [key for key in state if key == "lastSize" or key.startswith(CRACK)]:
        del state[key]
    save_state(state)
    say("New game: the starting code is back, and so are your three lives.")
    look(state)


# ---------------------------------------------------------------- the field

def read_field() -> Field:
    """Every function above 0, the biggest first (complexipy lists the ones at 0 too: they are left out)."""
    run = exec_([complexipy(), MEASURED, "--plain", "--max-complexity-allowed", "0"])
    functions = []
    for line in lines(run.out):
        score = SCORE.match(line.strip())
        if score and int(score["score"]) > 0:
            functions.append(FunctionSize(score["function"], int(score["score"])))
    functions.sort(key=lambda function: function.size, reverse=True)
    return Field(sum(function.size for function in functions), functions)


def show(field: Field, state: State, before: int | None) -> None:
    say(size_line(field.size, state, before))
    width = max((len(function.function) for function in field.functions), default=0) + 2
    for function in field.functions:
        mark = ("     ✶ " if FANCY else "     + ") if function.is_shard else "       "
        say(mark + f"{function.function + '()':<{width}}  {function.size:>3}"
            + ("   frost shard" if function.is_shard else ""))


def size_line(size: int, state: State, before: int | None) -> str:
    maximum = max(1, int_of(state, "maxSize"))
    filled = int(size * BAR_WIDTH / maximum + 0.5)
    line = ("  ❄  " if FANCY else "  *  ") + "FROST GOLEM   size " \
        + ("█" if FANCY else "#") * filled + ("░" if FANCY else ".") * (BAR_WIDTH - filled) \
        + f"  {size:>3}"
    if before is not None:
        change = size - before
        line += "      " if change == 0 else f"  {change:>+4d}"
    return line + "   lives " + lives_left(int_of(state, "lives"))


def judge_call(state: State, call: int, before: int | None, size: int) -> None:
    if call != size:
        say(f"     Your call: {call}. The size is {size}.")
    elif before is None:
        say("     Right call, but nobody saw the size before this move: look first, next time.")
    elif before == size:
        say("     Right call, but the size did not change: no perfect call.")
    else:
        state["perfect"] = str(int_of(state, "perfect") + 1)
        say(("     ❄ " if FANCY else "     ! ") + "PERFECT CALL!")


def celebrate(state: State) -> None:
    perfect = int_of(state, "perfect")
    say("")
    say("IN THE SIMULATION, THE GOLEM IS BACK TO ITS NORMAL SIZE.")
    say("Your moves are ready for the maintenance crew, who will take them on site, to the golem and the pumps.")
    say(f"You made it with {lives_left(int_of(state, 'lives'))} and {perfect} perfect call{'' if perfect == 1 else 's'}.")
    say("Check it: 'uv run complexipy frost_map --max-complexity-allowed 5' is green. "
        "Then look back with 'git log': which move counted most, and why?")
    show_cracks(state)


def show_cracks(state: State) -> None:
    cracks = sorted((int(key[len(CRACK):]), what) for key, what in state.items() if key.startswith(CRACK))
    if not cracks:
        return
    say("The moves that cracked the Great Frost (undone, so not in 'git log'):")
    for move, what in cracks:
        say(f"     move {move}: {what}")


def show_last(state: State) -> None:
    if "lastSize" in state:
        say(size_line(int_of(state, "lastSize"), state, None))
    else:
        say("     lives " + lives_left(int_of(state, "lives")))


def lives_left(left: int) -> str:
    full, lost = ("♥", "♡") if FANCY else ("<3 ", "-- ")
    return (full * left + lost * (LIVES - left)).strip()


def remember(state: State, field: Field) -> None:
    state["lastSize"] = str(field.size)
    state["maxSize"] = str(max(int_of(state, "maxSize"), field.size))


# ---------------------------------------------------------------- git, the referee

def git_is_ready() -> bool:
    if not git("rev-parse", "--is-inside-work-tree").ok:
        say("The golem needs git to keep score. In this folder: git init, git add ., git commit -m start")
        return False
    if not git("rev-parse", "--verify", "-q", "HEAD").ok:
        say("Commit the starting code first: git add . && git commit -m start")
        return False
    return True


def move_in_progress() -> bool:
    return git("status", "--porcelain", "--", *CODE).out.strip() != ""


def revert() -> None:
    git("reset", "-q", "--", *CODE)
    git("checkout", "-q", "HEAD", "--", *CODE)
    git("clean", "-fdq", "--", *CODE)


def commit(message: str) -> None:
    git("add", "-A", "--", *CODE)
    identity = [] if git("config", "user.email").out.strip() \
        else ["-c", "user.name=Frost Golem", "-c", "user.email=golem@xmas.town"]
    run = git(*identity, "commit", "-q", "--no-verify", "-m", message, "--", *CODE)
    if not run.ok:
        say("git could not commit the move:")
        say(run.out)


def git_root() -> str:
    return git("rev-parse", "--show-toplevel").out.strip()


def git(*args: str) -> Run:
    return exec_(["git", *args])


# ---------------------------------------------------------------- the tools

def python(*args: str) -> Run:
    return exec_([sys.executable, *args])


def complexipy() -> str | None:
    scripts = str(Path(sys.executable).parent)
    return shutil.which("complexipy", path=scripts + os.pathsep + os.environ.get("PATH", ""))


def has_pytest() -> bool:
    return python("-c", "import pytest").ok


def print_errors(run: Run) -> None:
    errors = []
    for line in lines(run.out):
        line = line.strip()
        error = re.match(r"^E\s+(\w*Error\b.*)$", line)
        if error:
            errors.append("  " + error.group(1))
        elif line.startswith(("FAILED ", "ERROR ")) or re.match(r"^\w*Error:", line):
            errors.append(re.sub(r"tests[\\/]\w+\.py::", "", line))
    for error in list(dict.fromkeys(errors))[:6]:
        say("     " + error)


# ---------------------------------------------------------------- plumbing

def exec_(command: list[str]) -> Run:
    try:
        result = subprocess.run(command, capture_output=True, text=True, encoding="utf-8", errors="replace",
                                env={**os.environ, "PYTHONIOENCODING": "utf-8", "NO_COLOR": "1", "COLUMNS": "200"})
        return Run(result.returncode, result.stdout + result.stderr)
    except OSError as error:
        return Run(127, f"Cannot run program {command[0]}: {error}")


def lines(text: str) -> list[str]:
    return [line for line in text.splitlines() if line.strip()]


def load_state() -> State:
    state: State = {}
    if STATE.exists():
        for line in STATE.read_text(encoding="utf-8").splitlines():
            if "=" in line and not line.startswith("#"):
                key, value = line.split("=", 1)
                state[key.strip()] = value.strip()
    for key, value in {"lives": str(LIVES), "moves": "0", "perfect": "0", "maxSize": "0"}.items():
        state.setdefault(key, value)
    state.setdefault("start", git("rev-parse", "HEAD").out.strip())
    return state


def save_state(state: State) -> None:
    content = ["# The Frost Golem: your game, on this machine only", *(f"{k}={v}" for k, v in state.items())]
    STATE.write_text("\n".join(content) + "\n", encoding="utf-8")


def int_of(state: State, key: str) -> int:
    return int(state.get(key, "0"))


def parse_call(arg: str) -> int | None:
    return int(arg) if arg.isdigit() else None


def describe(words: list[str]) -> str:
    """What the move does, in the player's words: one line, for the commit message and the .golem file."""
    return " ".join(" ".join(words).split())


def usage() -> None:
    say("The Frost Golem")
    say("  uv run golem.py look        look at the golem's size, between two moves")
    say("  uv run golem.py play <n> [what you did]")
    say("                              play your move, with your call: the size it will leave")
    say("                              (what you did is optional: it goes in the move's commit)")
    say("  uv run golem.py restart     new game: the starting code, three lives")


def say(line: str) -> None:
    print(line)


if __name__ == "__main__":
    main(sys.argv[1:])
