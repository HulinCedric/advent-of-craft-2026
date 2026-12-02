BASE_GIFT = 1
# Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
SAFETY_TOY_MAX_AGE = 13
# The mayor's kid gets double (see the brief). Don't touch it.
MAYORS_KID = "Timmy"
# Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
LITTLE_NICE_MAX_AGE = 10


def _nice_bonus(nice: bool) -> int:
    return 2 if nice else 0


def _safety_toy(age: int) -> int:
    return 1 if age < SAFETY_TOY_MAX_AGE else 0


def _mayors_kid_factor(child_name: str) -> int:
    return 2 if child_name == MAYORS_KID else 1


def _little_nice_bonus(nice: bool, age: int) -> int:
    return 1 if nice and age < LITTLE_NICE_MAX_AGE else 0


class GiftAllocator:
    # The mayor's office reads this for the annual report. Do not remove.
    _total_gifts = 0

    def allocate(self, child_name: str, age: int, nice: bool) -> int:
        gifts = (
            (BASE_GIFT + _nice_bonus(nice) + _safety_toy(age)) * _mayors_kid_factor(child_name)
            + _little_nice_bonus(nice, age)
        )

        GiftAllocator._total_gifts += gifts
        return gifts

    @classmethod
    def total_gifts(cls) -> int:
        return cls._total_gifts
