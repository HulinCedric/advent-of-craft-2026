/**
 * The frost map the Frost Golem reads every night, to know where the Great Frost needs refreezing.
 *
 * The survey comes in one row per string: 'X' is a crack, '.' is solid frost. On the map, a crack stays an 'X'
 * and every block of solid frost shows how many of its eight neighbours are cracked. Rows are separated by '\n'.
 */
const CRACK = 'X';

const NEIGHBOURS = [
  { dy: -1, dx: -1 }, { dy: -1, dx: 0 }, { dy: -1, dx: 1 },
  { dy: 0, dx: -1 }, { dy: 0, dx: 1 },
  { dy: 1, dx: -1 }, { dy: 1, dx: 0 }, { dy: 1, dx: 1 },
];

export function render(frost: readonly string[]): string {
  return frost.map((_, y) => renderRow(frost, y)).join('\n');
}

function renderRow(frost: readonly string[], y: number): string {
  return [...frost[y]].map((_, x) => renderBlock(frost, y, x)).join('');
}

function renderBlock(frost: readonly string[], y: number, x: number): string {
  if (isCracked(frost, y, x)) {
    return CRACK;
  }
  return String(cracksAround(frost, y, x));
}

function cracksAround(frost: readonly string[], y: number, x: number): number {
  return NEIGHBOURS.filter(({ dy, dx }) => isCracked(frost, y + dy, x + dx)).length;
}

function isCracked(frost: readonly string[], y: number, x: number): boolean {
  return isOnTheMap(frost, y, x) && frost[y][x] === CRACK;
}

function isOnTheMap(frost: readonly string[], y: number, x: number): boolean {
  return y >= 0 && y < frost.length && x >= 0 && x < frost[y].length;
}
