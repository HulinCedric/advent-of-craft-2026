from dataclasses import dataclass
from datetime import datetime


@dataclass(frozen=True)
class Ticket:
    line: str
    code: str
    level: str
    at: datetime

    def punch(self) -> str:
        return f"{self.line}/{self.code}/{self.level[0]}/{int(self.at.timestamp())}"
