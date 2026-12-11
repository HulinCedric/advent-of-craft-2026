import type { Forecast } from './forecast.ts';
import type { Route } from './route.ts';

export interface WeatherStation {
  forecastFor(route: Route): Forecast;
}
