from reindeer_scheduling.reindeer_scheduling_error import ReindeerSchedulingError


class SleighCapacityError(ReindeerSchedulingError):
    """Raised when the sleigh team size is outside acceptable bounds."""
