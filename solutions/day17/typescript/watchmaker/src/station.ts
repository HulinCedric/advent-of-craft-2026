export const STATIONS = ["PUMPS", "MILL", "FOUNDRY", "SLEIGH", "RESERVOIR"] as const;
export type Station = (typeof STATIONS)[number];

export function stationNamed(name: string): Station {
  const station = STATIONS.find((candidate) => candidate === name);
  if (!station) throw new Error(`No station named ${name}`);
  return station;
}
