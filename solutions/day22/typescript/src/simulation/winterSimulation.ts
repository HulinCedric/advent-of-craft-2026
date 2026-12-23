import { CONSUMERS, labelOf, needOf, type Consumer } from "../consumer.js";
import { NightReport } from "./nightReport.js";
import { Nights, tonight, WINTER_SEED } from "./nights.js";

/**
 * Alberon's telemetry. Replays tonight, then a whole winter of nights, and reports.
 * Usage: npm run simulate [-- 10000]
 */
const RULE = "  -------------------------------------------------------------";

const nights = process.argv[2] ? Number.parseInt(process.argv[2], 10) : 10_000;
showTonight();
winter(nights);

function showTonight(): void {
  const report = NightReport.of(tonight());
  console.log();
  console.log("  CHRISTMAS TOWN  |  WATER NETWORK  |  night of 22 December");
  console.log("  =============================================================");
  console.log(`  ${"FROST RESERVOIR".padEnd(46)} ${grouped(report.network.reservoirLitres).padStart(11)} L`);
  console.log(RULE);
  for (const consumer of CONSUMERS) {
    const proposal = report.proposals.find((p) => p.consumer === consumer);
    if (!proposal) throw new Error(`no proposal for ${consumer}`);
    const delivered = report.result.delivered(consumer);
    console.log(
      `  ${labelOf(consumer).padEnd(16)} ${`(${proposal.priority.toLowerCase()})`.padEnd(14)} ` +
        `${grouped(delivered).padStart(8)} / ${grouped(proposal.requestedLitres).padStart(6)} L   ` +
        status(consumer, delivered, proposal.requestedLitres),
    );
  }
  console.log(RULE);
  console.log(`  ${"Left in the reservoir".padEnd(46)} ${grouped(report.result.remainingLitres).padStart(11)} L`);
  console.log();
}

function status(consumer: Consumer, delivered: number, requested: number): string {
  if (delivered >= requested) {
    return "[ ok ]";
  }
  return needOf(consumer) === "ESSENTIAL" ? "[DRY!]" : "[ low ]";
}

function winter(count: number): void {
  const winterNights = new Nights(WINTER_SEED);
  let held = 0;
  let shortages = 0;
  let priorityViolations = 0;
  let selfPriorities = 0;
  let unexplained = 0;
  let unaccountedLitres = 0;

  for (let i = 0; i < count; i++) {
    const report = NightReport.of(winterNights.next());
    if (report.held) held++;
    if (report.essentialShortage) shortages++;
    if (report.discretionaryServedDuringShortage) priorityViolations++;
    if (report.aiDecidedForOthers) selfPriorities++;
    if (report.unaccountedLitres !== 0) {
      unexplained++;
      unaccountedLitres += Math.abs(report.unaccountedLitres);
    }
  }

  console.log("  WINTER SIMULATION");
  console.log(RULE);
  line("Simulated nights", count);
  line("Nights the Water Agreement held", held);
  line("Nights with essential needs short", shortages);
  line("Discretionary served before essentials", priorityViolations);
  line("Deliveries changed by the AI's own priority", selfPriorities);
  line("Nights with unaccounted water", unexplained);
  line("Litres unaccounted for", unaccountedLitres);
  console.log(RULE);

  if (held === count) {
    restored();
  } else {
    console.log(`  ${"Water network".padEnd(46)} ${"UNSTABLE".padStart(13)}`);
    console.log();
  }
}

function line(label: string, value: number): void {
  console.log(`  ${label.padEnd(46)} ${grouped(value).padStart(13)}`);
}

function grouped(value: number): string {
  return value.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ",");
}

function restored(): void {
  console.log("  Every litre accounted for.");
  console.log();
  console.log("  ~~~  WATER NETWORK RESTORED  ~~~");
  console.log();
  console.log('  "I went down to the square this morning.');
  console.log("   Someone had turned the fountain back on.");
  console.log("   I'd forgotten what it sounded like.\"");
  console.log("                                          Alberon");
  console.log();
}
