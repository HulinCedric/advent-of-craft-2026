export class Beat {
  constructor(readonly periodMs: number) {
    if (periodMs <= 0 || periodMs % 1000 !== 0) {
      throw new Error(`The beat must be a whole number of seconds: ${periodMs} ms`);
    }
  }

  atOrBefore(at: Date): Date {
    const seconds = Math.floor(at.getTime() / 1000);
    const period = this.periodMs / 1000;
    return new Date((seconds - (((seconds % period) + period) % period)) * 1000);
  }

  before(at: Date): Date {
    const mark = this.atOrBefore(at);
    return mark.getTime() === at.getTime() ? new Date(mark.getTime() - this.periodMs) : mark;
  }
}
