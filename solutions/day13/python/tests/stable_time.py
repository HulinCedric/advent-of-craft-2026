from datetime import datetime, timedelta

NOW = datetime(2026, 12, 13, 18, 0)


def hours_ago(hours: float, plus_minutes: int = 0) -> datetime:
    return NOW - timedelta(hours=hours) + timedelta(minutes=plus_minutes)
