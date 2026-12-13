import { describe, expect, it } from 'vitest';
import { ReindeerBuilder } from '../src/reindeerBuilder.ts';
import { ReindeerSchedulingError } from '../src/reindeerSchedulingError.ts';

describe('ReindeerBuilder', () => {
  it('should build reindeer with identifier', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Dasher').withSpeedRating(42.5).build();
    expect(reindeer.identifier).toBe('R-001');
  });

  it('should build reindeer with name', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Dasher').withSpeedRating(42.5).build();
    expect(reindeer.name).toBe('Dasher');
  });

  it('should build reindeer with speed rating', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Dasher').withSpeedRating(42.5).build();
    expect(reindeer.speedRating).toBe(42.5);
  });

  it('should not be lead reindeer by default', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Dasher').withSpeedRating(42.5).build();
    expect(reindeer.isLeadReindeer).toBe(false);
  });

  it('should mark as lead reindeer', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Rudolph').withSpeedRating(55.0).asLeadReindeer().build();
    expect(reindeer.isLeadReindeer).toBe(true);
  });

  it('should mark as unfit for duty', () => {
    const reindeer = ReindeerBuilder.aReindeer()
      .withIdentifier('R-001').withName('Dasher').withSpeedRating(42.5).unfitForDuty().build();
    expect(reindeer.isFitForDuty).toBe(false);
  });

  it('should return same builder for chaining', () => {
    const builder = ReindeerBuilder.aReindeer();
    expect(builder.withName('Dasher')).toBe(builder);
  });

  it('should wrap validation error when name is missing', () => {
    const builder = ReindeerBuilder.aReindeer().withIdentifier('R-001').withSpeedRating(42.5);
    expect(() => builder.build()).toThrow(ReindeerSchedulingError);
  });
});
