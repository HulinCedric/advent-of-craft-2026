import { beforeEach, describe, expect, it, vi } from 'vitest';
import { Forecast } from '../src/forecast.ts';
import { ROUTES } from '../src/route.ts';
import { SleighDispatcher } from '../src/sleighDispatcher.ts';
import type { DepartureBoard } from '../src/departureBoard.ts';
import type { FlightControl } from '../src/flightControl.ts';
import type { Route } from '../src/route.ts';
import type { Sleigh } from '../src/sleigh.ts';
import type { WeatherStation } from '../src/weatherStation.ts';

describe('Sleigh dispatcher', () => {
  const weather = { forecastFor: vi.fn<WeatherStation['forecastFor']>() };
  const control = { clear: vi.fn<FlightControl['clear']>() };
  const board = { announce: vi.fn<DepartureBoard['announce']>() };
  const dispatcher = new SleighDispatcher(weather, control, board);

  const sleigh = (loadKg: number, reindeer: number): Sleigh => ({
    callSign: 'RUDOLPH-1',
    loadKg,
    reindeer,
    route: 'NORTH_ATLANTIC',
  });

  const night = (forecast: Forecast, cleared: boolean) => {
    weather.forecastFor.mockImplementation((route) => (route === 'NORTH_ATLANTIC' ? forecast : Forecast.storm()));
    control.clear.mockImplementation((callSign, route) => callSign === 'RUDOLPH-1' && route === 'NORTH_ATLANTIC' && cleared);
  };

  beforeEach(() => {
    vi.resetAllMocks();
  });

  it.each(ROUTES)('dispatches a ready sleigh and announces it on its own route (%s)', (route: Route) => {
    weather.forecastFor.mockReturnValue(Forecast.clear());
    control.clear.mockReturnValue(true);

    expect(dispatcher.dispatch({ callSign: 'COMET-3', loadKg: 300, reindeer: 8, route })).toBe(true);

    expect(weather.forecastFor).toHaveBeenCalledWith(route);
    expect(control.clear).toHaveBeenCalledWith('COMET-3', route);
    expect(board.announce).toHaveBeenCalledExactlyOnceWith('COMET-3', route);
  });

  it('grounds a sleigh that flight control does not clear, without announcing it', () => {
    night(Forecast.clear(), false);

    expect(dispatcher.dispatch(sleigh(300, 8))).toBe(false);

    expect(board.announce).not.toHaveBeenCalled();
  });

  describe('load', () => {
    it('a sleigh loaded exactly to the limit flies', () => {
      night(Forecast.clear(), true);

      expect(dispatcher.dispatch(sleigh(1_200, 8))).toBe(true);
    });

    it('one kilo over the limit grounds the sleigh before asking anyone', () => {
      expect(dispatcher.dispatch(sleigh(1_201, 8))).toBe(false);

      expect(weather.forecastFor).not.toHaveBeenCalled();
      expect(control.clear).not.toHaveBeenCalled();
      expect(board.announce).not.toHaveBeenCalled();
    });
  });

  describe('weather', () => {
    it('a storm on the route grounds the sleigh', () => {
      night(Forecast.storm(), true);

      expect(dispatcher.dispatch(sleigh(300, 9))).toBe(false);

      expect(board.announce).not.toHaveBeenCalled();
    });

    it('in fog, nine reindeer fly', () => {
      night(Forecast.fog(), true);

      expect(dispatcher.dispatch(sleigh(300, 9))).toBe(true);
    });

    it('in fog, eight reindeer stay on the ground', () => {
      night(Forecast.fog(), true);

      expect(dispatcher.dispatch(sleigh(300, 8))).toBe(false);

      expect(board.announce).not.toHaveBeenCalled();
    });
  });

  describe('reindeer', () => {
    it('seven reindeer stay on the ground', () => {
      night(Forecast.clear(), true);

      expect(dispatcher.dispatch(sleigh(300, 7))).toBe(false);

      expect(board.announce).not.toHaveBeenCalled();
    });
  });
});
