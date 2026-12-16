from collections.abc import Callable
from datetime import datetime

Command = Callable[[datetime, str], None]


class Switchboard:
    def __init__(self) -> None:
        self._lines: dict[str, Command] = {}

    def on(self, name: str, command: Command) -> "Switchboard":
        if name in self._lines:
            raise RuntimeError(f"Two commands named {name}")
        self._lines[name] = command
        return self

    def route(self, at: datetime, name: str, operand: str) -> None:
        command = self._lines.get(name)
        if command is None:
            raise ValueError(f"Unknown command {name}, expected one of {self.names()}")
        command(at, operand)

    def names(self) -> list[str]:
        return list(self._lines)
