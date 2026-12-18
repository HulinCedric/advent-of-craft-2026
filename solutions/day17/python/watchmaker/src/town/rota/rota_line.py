from dataclasses import dataclass
from datetime import time


@dataclass(frozen=True)
class RotaLine:
    start: time
    end: time
    clerk: str

    def covers(self, at: time) -> bool:
        if self.start < self.end:
            return self.start <= at < self.end
        return at >= self.start or at < self.end
