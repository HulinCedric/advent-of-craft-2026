export type Flight = { start: Date; end: Date };

export type Reindeer = { name: string; healthy: boolean; flights: Flight[] };

export const timeWithin = (flight: Flight, from: Date, to: Date): number => {
  const overlapStart = Math.max(flight.start.getTime(), from.getTime());
  const overlapEnd = Math.min(flight.end.getTime(), to.getTime());
  return Math.max(overlapEnd - overlapStart, 0);
};
