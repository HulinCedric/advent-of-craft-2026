from datetime import UTC, datetime, timedelta


class Beat:
    def __init__(self, period: timedelta):
        if period <= timedelta(0) or period.microseconds != 0:
            raise ValueError(f"The beat must be a whole number of seconds: {period}")
        self.period = period

    def at_or_before(self, at: datetime) -> datetime:
        seconds = int(at.timestamp())
        return datetime.fromtimestamp(seconds - seconds % int(self.period.total_seconds()), UTC)

    def before(self, at: datetime) -> datetime:
        mark = self.at_or_before(at)
        return mark - self.period if mark == at else mark
