from datetime import date


class DeliveryLedger:

    def __init__(self, night: date):
        self._night = night
        self._lines = []

    def record(self, gift, code):
        if code is None:
            return
        self._lines.append(self._night.isoformat() + ";" + gift.get_id() + ";" + code)

    def lines(self) -> list[str]:
        return list(self._lines)

    def find_last_code(self, gift_id):
        last = None
        for line in self._lines:
            parts = line.split(";")
            if parts[1] == gift_id:
                last = parts[2]
        return last

    def count_by_code(self) -> dict[str, int]:
        counts = {}
        for line in self._lines:
            code = line.split(";")[2]
            if code in counts:
                counts[code] = counts[code] + 1
            else:
                counts[code] = 1
        return dict(sorted(counts.items()))
