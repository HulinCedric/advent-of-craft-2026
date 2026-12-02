const BASE_GIFT = 1;
// Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
const SAFETY_TOY_MAX_AGE = 13;
// The mayor's kid gets double (see the brief). Don't touch it.
const MAYORS_KID = "Timmy";
// Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
const LITTLE_NICE_MAX_AGE = 10;

const niceBonus = (nice: boolean): number => (nice ? 2 : 0);
const safetyToy = (age: number): number => (age < SAFETY_TOY_MAX_AGE ? 1 : 0);
const mayorsKidFactor = (childName: string): number => (childName === MAYORS_KID ? 2 : 1);
const littleNiceBonus = (nice: boolean, age: number): number =>
  nice && age < LITTLE_NICE_MAX_AGE ? 1 : 0;

export class GiftAllocator {
  // The mayor's office reads this for the annual report. Do not remove.
  private static _totalGifts = 0;

  allocate(childName: string, age: number, nice: boolean): number {
    const gifts =
      (BASE_GIFT + niceBonus(nice) + safetyToy(age)) * mayorsKidFactor(childName) +
      littleNiceBonus(nice, age);

    GiftAllocator._totalGifts += gifts;
    return gifts;
  }

  static get totalGifts(): number {
    return GiftAllocator._totalGifts;
  }
}
