import type { Route } from './route.ts';

export interface FlightControl {
  clear(callSign: string, route: Route): boolean;
}
