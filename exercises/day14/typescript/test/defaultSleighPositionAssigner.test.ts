import { describe, expect, it } from 'vitest';
import { DefaultSleighPositionAssigner } from '../src/defaultSleighPositionAssigner.ts';
import type { Reindeer } from '../src/reindeer.ts';
import { ReindeerImpl } from '../src/reindeerImpl.ts';
import { SleighCapacityError } from '../src/sleighCapacityError.ts';

const reindeer = (name: string, speed: number): Reindeer => new ReindeerImpl(`R-${name}`, name, speed, false, true);
const rudolph = (speed: number): Reindeer => new ReindeerImpl('R-Rudolph', 'Rudolph', speed, true, true);
const unfit = (name: string, speed: number): Reindeer => new ReindeerImpl(`R-${name}`, name, speed, false, false);
const names = (formation: readonly Reindeer[]): string[] => formation.map((r) => r.name);

describe('DefaultSleighPositionAssigner', () => {
  const assigner = new DefaultSleighPositionAssigner();

  it('should assign Rudolph to position zero', () => {
    const formation = assigner.assignPositions([reindeer('Comet', 44.1), rudolph(30.0)]);
    expect(formation[0].name).toBe('Rudolph');
  });

  it('should assign fastest reindeer first', () => {
    const formation = assigner.assignPositions([
      reindeer('Vixen', 39.8), rudolph(55.0), reindeer('Comet', 44.1), reindeer('Dasher', 42.5),
    ]);
    expect(names(formation)).toEqual(['Rudolph', 'Comet', 'Dasher', 'Vixen']);
  });

  it('should filter out unfit reindeer', () => {
    const formation = assigner.assignPositions([rudolph(55.0), unfit('Comet', 44.1), reindeer('Dasher', 42.5)]);
    expect(names(formation)).toEqual(['Rudolph', 'Dasher']);
  });

  it('should throw SleighCapacityError for team of one', () => {
    expect(() => assigner.assignPositions([rudolph(55.0)])).toThrow(SleighCapacityError);
  });

  it('should throw SleighCapacityError for null list', () => {
    expect(() => assigner.assignPositions(null)).toThrow(SleighCapacityError);
  });

  it('should throw SleighCapacityError when not enough fit reindeer', () => {
    expect(() => assigner.assignPositions([rudolph(55.0), unfit('Comet', 44.1)])).toThrow(SleighCapacityError);
  });

  it('should return unmodifiable formation', () => {
    const formation = assigner.assignPositions([rudolph(55.0), reindeer('Comet', 44.1)]);
    expect(() => (formation as Reindeer[]).push(reindeer('Dasher', 42.5))).toThrow(TypeError);
  });

  it('should use injected speed calculator', () => {
    const slowestFirst = new DefaultSleighPositionAssigner({ calculateEffectiveSpeed: (r) => -r.speedRating });
    const formation = slowestFirst.assignPositions([rudolph(55.0), reindeer('Comet', 44.1), reindeer('Vixen', 39.8)]);
    expect(names(formation)).toEqual(['Rudolph', 'Vixen', 'Comet']);
  });

  it('should reject null speed calculator', () => {
    expect(() => new DefaultSleighPositionAssigner(null)).toThrow(RangeError);
  });
});
