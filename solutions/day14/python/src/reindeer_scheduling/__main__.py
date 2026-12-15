from reindeer_scheduling.scheduler import STANDARD_TEAM, formation


def main():
    print("=== Sleigh Formation ===")
    for i, r in enumerate(formation(STANDARD_TEAM)):
        label = " [LEAD]" if i == 0 else ""
        print(f"  Position {i + 1}: {r.name:<10} ({r.speed:.1f} mph){label}")


if __name__ == "__main__":
    main()
