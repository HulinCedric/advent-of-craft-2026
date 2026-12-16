import type { Beat } from "../clock/beat.js";
import type { Board } from "./board.js";
import { Frame } from "./frame.js";

export class Painter {
  private frame = Frame.blank();

  constructor(private readonly board: Board, private readonly beat: Beat) {}

  before(event: Date): void {
    this.paint(this.beat.before(event));
  }

  at(now: Date): Frame {
    this.paint(this.beat.atOrBefore(now));
    return this.frame;
  }

  private paint(mark: Date): void {
    if (mark.getTime() > this.frame.paintedAt.getTime()) {
      this.frame = new Frame(mark, this.board.paint(mark));
    }
  }
}
