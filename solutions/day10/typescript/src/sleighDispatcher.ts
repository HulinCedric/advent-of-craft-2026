import type { DepartureBoard } from './departureBoard.ts';
import type { FlightControl } from './flightControl.ts';
import type { Sleigh } from './sleigh.ts';
import type { WeatherStation } from './weatherStation.ts';

export const MAX_LOAD_KG = 1_200;
export const MIN_REINDEER = 8;

export class SleighDispatcher {
  private readonly weather: WeatherStation;
  private readonly control: FlightControl;
  private readonly board: DepartureBoard;

  constructor(weather: WeatherStation, control: FlightControl, board: DepartureBoard) {
    this.weather = weather;
    this.control = control;
    this.board = board;
  }

  dispatch(sleigh: Sleigh): boolean {
    if (sleigh.loadKg > MAX_LOAD_KG) {
      return false;
    }

    const forecast = this.weather.forecastFor(sleigh.route);
    if (forecast.stormy) {
      return false;
    }

    const reindeerNeeded = forecast.foggy ? MIN_REINDEER + 1 : MIN_REINDEER;
    if (sleigh.reindeer < reindeerNeeded) {
      return false;
    }

    const cleared = this.control.clear(sleigh.callSign, sleigh.route);
    if (cleared) {
      this.board.announce(sleigh.callSign, sleigh.route);
    }
    return cleared;
  }
}
