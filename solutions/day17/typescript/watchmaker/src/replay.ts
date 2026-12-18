import { readFileSync } from "node:fs";
import { Report } from "./archive/report.js";
import { writeLedger } from "./history/ledger-export.js";

const options = process.argv.slice(2);
const ledger = options.includes("--ledger");
const sources = options.filter((option) => option !== "--ledger");
if (sources.length !== 1) {
  throw new Error('Use replay.ts <file> or "<report>", optionally with --ledger');
}
const source = sources[0];
const lines = source.includes("|") ? [source] : readFileSync(source, "utf8").split(/\r?\n/);
for (const line of lines) {
  if (!line.trim() || line.startsWith("#")) continue;
  const report = Report.parse(line);
  console.log(`${report.id}  ${report.station}  ${report.replay()}`);
  if (ledger) writeLedger(report.run().ledger(), (row) => console.log(row));
}
