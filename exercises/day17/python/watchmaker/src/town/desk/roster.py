class Roster:
    def __init__(self) -> None:
        self._clerk: str | None = None

    def hand_over_to(self, name: str) -> None:
        self._clerk = name

    def stand_down(self) -> None:
        self._clerk = None

    def clerk(self) -> str | None:
        return self._clerk

    def desk_empty(self) -> bool:
        return self._clerk is None
