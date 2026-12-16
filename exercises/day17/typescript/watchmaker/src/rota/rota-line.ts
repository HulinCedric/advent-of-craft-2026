export class RotaLine {
  constructor(readonly from: string, readonly to: string, readonly clerk: string) {}

  covers(time: string): boolean {
    if (this.from < this.to) return time >= this.from && time < this.to;
    return time >= this.from || time < this.to;
  }
}
