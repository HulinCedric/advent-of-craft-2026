from __future__ import annotations

from abc import ABC, abstractmethod


class Reindeer(ABC):
    """Represents a reindeer in the Christmas Town sleigh scheduling system.

    This abstract base class defines the contract for all reindeer entities
    that participate in the annual sleigh scheduling operation.

    Author: Christmas Town Engineering Team
    Since: 1.0.0
    See also: ReindeerImpl, ReindeerFactory
    """

    @property
    @abstractmethod
    def identifier(self) -> str:
        """The unique identifier of this reindeer, never blank."""

    @property
    @abstractmethod
    def name(self) -> str:
        """The name of this reindeer, never blank."""

    @property
    @abstractmethod
    def speed_rating(self) -> float:
        """The speed rating of this reindeer in miles per hour, must be greater than zero."""

    @property
    @abstractmethod
    def is_lead_reindeer(self) -> bool:
        """Whether this reindeer is the lead reindeer (Rudolph)."""

    @property
    @abstractmethod
    def is_fit_for_duty(self) -> bool:
        """Whether this reindeer is currently fit for duty."""
