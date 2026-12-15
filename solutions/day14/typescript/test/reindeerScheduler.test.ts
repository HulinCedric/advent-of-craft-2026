import { describe, expect, it } from 'vitest';
import type { Reindeer } from '../src/reindeer.ts';
import { formation, STANDARD_TEAM } from '../src/reindeerScheduler.ts';

const fit = (name: string, speed: number): Reindeer => ({ name, speed, fitForDuty: true });
const unfit = (name: string, speed: number): Reindeer => ({ name, speed, fitForDuty: false });
const names = (team: Reindeer[]): string[] => formation(team).map((r) => r.name);

describe('Reindeer scheduler', () => {
  it('Rudolph leads even when he is not the fastest', () => {
    expect(names([fit('Comet', 44.1), fit('Rudolph', 30.0)])[0]).toBe('Rudolph');
  });

  it('the others fly fastest first', () => {
    expect(names([fit('Vixen', 39.8), fit('Rudolph', 55.0), fit('Comet', 44.1), fit('Dasher', 42.5)]))
      .toEqual(['Rudolph', 'Comet', 'Dasher', 'Vixen']);
  });

  it('unfit reindeer stay in the stable', () => {
    expect(names([fit('Rudolph', 55.0), unfit('Comet', 44.1), fit('Dasher', 42.5)])).toEqual(['Rudolph', 'Dasher']);
  });

  it('a team of one is refused', () => {
    expect(() => formation([fit('Rudolph', 55.0)])).toThrow(new RangeError('Team size must be 2-9, got: 1'));
  });

  it('a team of ten is refused', () => {
    const team = [...STANDARD_TEAM, fit('Olive', 38.0)];
    expect(() => formation(team)).toThrow(new RangeError('Team size must be 2-9, got: 10'));
  });

  it('a team needs two fit reindeer', () => {
    expect(() => formation([fit('Rudolph', 55.0), unfit('Comet', 44.1)]))
      .toThrow(new RangeError('Not enough fit reindeer for duty, got: 1'));
  });
});
