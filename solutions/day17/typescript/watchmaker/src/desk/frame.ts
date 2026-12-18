import type { Tile } from "./tile.js";

export class Frame {
  constructor(readonly paintedAt: Date, readonly tiles: readonly Tile[]) {}

  static blank(): Frame {
    return new Frame(new Date(-8.64e15), []);
  }
}
