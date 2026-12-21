from enum import Enum


class Priority(Enum):
    """From the most urgent to the least."""

    CRITICAL = 1
    HIGH = 2
    NORMAL = 3
    LOW = 4
