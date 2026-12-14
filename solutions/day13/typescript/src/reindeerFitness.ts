import { type Reindeer, timeWithin } from "./reindeer.ts";

const HOUR = 60 * 60 * 1000;
const MAX_FLIGHT_TIME = 8 * HOUR;
const REST_WINDOW = 24 * HOUR;

export class ReindeerFitness {
  private readonly clock: () => Date;

  constructor(clock: () => Date) {
    this.clock = clock;
  }

  canFly(reindeer: Reindeer): boolean {
    return reindeer.healthy && !this.needsRest(reindeer);
  }

  private needsRest(reindeer: Reindeer): boolean {
    return this.flightTimeInRestWindow(reindeer) > MAX_FLIGHT_TIME;
  }

  private flightTimeInRestWindow(reindeer: Reindeer): number {
    const now = this.clock();
    const windowStart = new Date(now.getTime() - REST_WINDOW);
    return reindeer.flights.reduce((total, flight) => total + timeWithin(flight, windowStart, now), 0);
  }
}
