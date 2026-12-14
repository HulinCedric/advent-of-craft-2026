import { DatabaseSync } from "node:sqlite";
import { DistributeWaterService } from "./application/distributeWaterService";
import { createApp } from "./api/createApp";
import { initializeSchema } from "./infrastructure/initializeSchema";
import { ConsoleDashboardNotifier } from "./infrastructure/secondary/consoleDashboardNotifier";
import { ConsoleValveController } from "./infrastructure/secondary/consoleValveController";
import { SqlZoneRepository } from "./infrastructure/secondary/sqlZoneRepository";

const database = new DatabaseSync("xmas-town.db");
initializeSchema(database);

const seedZone = database.prepare(`
  INSERT OR IGNORE INTO zones (id, name, requested_litres, priority)
  VALUES (?, ?, ?, ?)
`);
seedZone.run("decorations", "Atelier de décorations", 40, 0);
seedZone.run("network-repair", "Atelier de réparation du réseau", 20, 1);

const useCase = new DistributeWaterService(
  new SqlZoneRepository(database),
  new ConsoleValveController(),
  new ConsoleDashboardNotifier(),
);

const port = Number(process.env.PORT ?? 3000);
createApp(useCase).listen(port, () => {
  console.log(`Xmas Town water API listening on port ${port}.`);
});
