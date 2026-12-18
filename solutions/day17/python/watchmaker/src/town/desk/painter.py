from datetime import datetime

from town.clock.beat import Beat
from town.desk.board import Board
from town.desk.frame import Frame


class Painter:
    def __init__(self, board: Board, beat: Beat):
        self._board = board
        self._beat = beat
        self._frame = Frame.blank()

    def before(self, event: datetime) -> None:
        self._paint(self._beat.before(event))

    def at(self, now: datetime) -> Frame:
        self._paint(self._beat.at_or_before(now))
        return self._frame

    def _paint(self, mark: datetime) -> None:
        if mark > self._frame.painted_at:
            self._frame = Frame(mark, self._board.paint(mark))
