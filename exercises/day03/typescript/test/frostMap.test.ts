import { describe, expect, it } from 'vitest';
import { render } from '../src/frostMap.js';

describe('the frost map of the Great Frost', () => {
  it('counts the cracks among the eight neighbours of each block', () => {
    const frost = [
      '.X..',
      '...X',
      'X...',
    ];

    expect(render(frost)).toBe([
      '1X21',
      '222X',
      'X111',
    ].join('\n'));
  });

  it('a frost without cracks is all zeros', () => {
    const frost = [
      '...',
      '...',
    ];

    expect(render(frost)).toBe([
      '000',
      '000',
    ].join('\n'));
  });

  it('a single block of frost has no neighbours', () => {
    expect(render(['.'])).toBe('0');
  });

  it('the edge of the Great Frost is not straight: rows can have different lengths', () => {
    const frost = [
      '.X.',
      'X',
      '..',
    ];

    expect(render(frost)).toBe([
      '2X1',
      'X',
      '11',
    ].join('\n'));
  });

  it('an empty survey gives an empty map', () => {
    expect(render([])).toBe('');
  });
});
