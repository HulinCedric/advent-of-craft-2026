export type Status = "down" | "in-progress" | "restored";

export type TownSystem = {
  id: string;
  name: string;
  status: Status;
};

export const systems: TownSystem[] = [
  { id: "frost-reservoir", name: "Frost Reservoir", status: "restored" },
  { id: "payroll", name: "Payroll", status: "restored" },
  { id: "control-center", name: "Control Center", status: "in-progress" },
  { id: "water-network", name: "Water network", status: "in-progress" },
  { id: "factory", name: "Factory", status: "in-progress" },
  { id: "sleigh-dispatch", name: "Sleigh dispatch", status: "in-progress" },
];
