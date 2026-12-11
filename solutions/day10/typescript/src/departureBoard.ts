import type { Route } from './route.ts';

export interface DepartureBoard {
  announce(callSign: string, route: Route): void;
}
