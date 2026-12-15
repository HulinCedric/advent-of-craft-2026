import type { Reindeer } from './reindeer.ts';

export const STANDARD_TEAM: readonly Reindeer[] = [
  { name: 'Rudolph', speed: 55.0, fitForDuty: true },
  { name: 'Comet', speed: 44.1, fitForDuty: true },
  { name: 'Prancer', speed: 43.2, fitForDuty: true },
  { name: 'Dasher', speed: 42.5, fitForDuty: true },
  { name: 'Donner', speed: 42.0, fitForDuty: true },
  { name: 'Blitzen', speed: 41.7, fitForDuty: true },
  { name: 'Dancer', speed: 41.0, fitForDuty: true },
  { name: 'Cupid', speed: 40.5, fitForDuty: true },
  { name: 'Vixen', speed: 39.8, fitForDuty: true },
];

const rudolphThenFastest = (a: Reindeer, b: Reindeer): number =>
  Number(a.name !== 'Rudolph') - Number(b.name !== 'Rudolph') || b.speed - a.speed;

export function formation(team: readonly Reindeer[]): Reindeer[] {
  if (team.length < 2 || team.length > 9) {
    throw new RangeError(`Team size must be 2-9, got: ${team.length}`);
  }
  const formation = team.filter((r) => r.fitForDuty).sort(rudolphThenFastest);
  if (formation.length < 2) {
    throw new RangeError(`Not enough fit reindeer for duty, got: ${formation.length}`);
  }
  return formation;
}
