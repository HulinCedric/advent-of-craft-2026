from __future__ import annotations

from dataclasses import dataclass
from datetime import date
from enum import Enum


@dataclass(frozen=True)
class Child:
    name: str
    age: int
    address: DeliveryAddress


@dataclass(frozen=True)
class Elf:
    name: str


@dataclass(frozen=True)
class Toy:
    name: str


@dataclass(frozen=True)
class DeliveryAddress:
    street: str
    city: str


@dataclass(frozen=True)
class Dock:
    number: int


@dataclass(frozen=True)
class WishLetter:
    number: int
    received_on: date
    reader: Elf
    child: Child
    wish: Toy
    status: WishLetterStatus


class WishLetterStatus(Enum):
    ACCEPTED = "accepted"


@dataclass(frozen=True)
class ProductionOrder:
    number: str
    due_on: date
    toy: Toy
    quantity: int
    covered_letters: tuple[WishLetter, ...]
    maker: Elf
    checker: Elf
    status: ProductionStatus


class ProductionStatus(Enum):
    DONE = "done"


@dataclass(frozen=True)
class Gift:
    toy: Toy
    for_child: Child


@dataclass(frozen=True)
class Parcel:
    reference: str
    weight_kg: float
    gifts: tuple[Gift, ...]


@dataclass(frozen=True)
class Delivery:
    slip_number: int
    date: date
    sleigh: int
    loader: Elf
    parcel: Parcel
    recipient: Child
    dispatched_from: Dock
    status: DeliveryStatus


class DeliveryStatus(Enum):
    DELIVERED = "delivered"
