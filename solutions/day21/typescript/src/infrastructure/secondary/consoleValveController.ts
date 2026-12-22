import type { ValveController } from "../../application/ports/valveController";
import type { WaterAllocation } from "../../domain/waterZone";

export class ConsoleValveController implements ValveController {
  apply(allocations: readonly WaterAllocation[]): void {
    for (const allocation of allocations) {
      console.log(`Vanne ouverte pour ${allocation.zoneName} : ${allocation.litres} L`);
    }
  }
}
