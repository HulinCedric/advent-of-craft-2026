import type { Station } from "../station.js";
import type { Level } from "./level.js";
import type { Signature } from "./signature.js";

export class Alarm {
  private currentLevel: Level;
  private red?: Date;
  private signedWith?: Signature;
  private closed?: Date;

  constructor(readonly station: Station, level: Level, readonly openedAt: Date) {
    this.currentLevel = level;
    if (level === "RED") this.red = openedAt;
  }

  raise(incoming: Level, at: Date): void {
    if (this.currentLevel === "YELLOW" && incoming === "RED") {
      this.currentLevel = "RED";
      this.red = at;
      this.signedWith = undefined;
    }
  }

  sign(signature: Signature): void {
    this.signedWith = signature;
  }

  close(at: Date): void {
    this.closed = at;
  }

  isOpen(): boolean {
    return this.closed === undefined;
  }

  isSigned(now: Date): boolean {
    return this.signedWith !== undefined && this.signedWith.holds(now);
  }

  neverSigned(): boolean {
    return this.signedWith === undefined;
  }

  get level(): Level { return this.currentLevel; }
  get redSince(): Date | undefined { return this.red; }
  get signature(): Signature | undefined { return this.signedWith; }
  get closedAt(): Date | undefined { return this.closed; }
}
