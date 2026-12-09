export type Forecast = {
  stormy: boolean;
  foggy: boolean;
};

export const Forecast = {
  clear: (): Forecast => ({ stormy: false, foggy: false }),
  storm: (): Forecast => ({ stormy: true, foggy: false }),
  fog: (): Forecast => ({ stormy: false, foggy: true }),
};
