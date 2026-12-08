from datetime import date

from xmastown_delivery.delivery_ledger import DeliveryLedger
from xmastown_delivery.delivery_planner import DeliveryPlanner
from xmastown_delivery.destination import Destination
from xmastown_delivery.gift import Gift

ledger = DeliveryLedger(date(2026, 12, 24))
planner = DeliveryPlanner(ledger)
planner.verbose = True

planner.choose_delivery_method(Gift("G001", "Wooden train", 1200, False), Destination("Rovaniemi", 120, False, False))
planner.choose_delivery_method(Gift("G002", "Snow globe", 800, False), Destination("Montréal", 4200, False, True))
planner.choose_delivery_method(Gift("G003", "Video game", 0, True), None)
planner.choose_delivery_method(Gift("G004", "Rocking horse", 32000, False), Destination("Tromsø", 380, False, False))

for line in ledger.lines():
    print(line)
print(", ".join(code + "=" + str(count) for code, count in ledger.count_by_code().items()))
