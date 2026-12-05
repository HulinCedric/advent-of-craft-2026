import csv
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class Elf:
    name: str
    workshop: str
    role: str
    shift: str


@dataclass(frozen=True)
class Workshop:
    name: str
    kind: str
    capacity_litres: int


def load_roster():
    with Path("data/elves.csv").open(newline="", encoding="utf-8") as file:
        elves = [Elf(**row) for row in csv.DictReader(file)]
    with Path("data/workshops.csv").open(newline="", encoding="utf-8") as file:
        workshops = {
            row["name"]: Workshop(row["name"], row["kind"], int(row["capacityLitres"]))
            for row in csv.DictReader(file)
        }
    return elves, workshops
