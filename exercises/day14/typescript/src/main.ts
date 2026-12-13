import { pathToFileURL } from 'node:url';
import { ReindeerSchedulerService } from './reindeerSchedulerService.ts';

/**
 * Entry point demonstrating the reindeer scheduling system.
 */
export function main(): void {
  const service = new ReindeerSchedulerService();

  const result = service.scheduleStandardTeam();

  if (result.isSuccess) {
    console.log('=== Sleigh Formation ===');
    const formation = result.formation;
    for (let i = 0; i < formation.length; i++) {
      const r = formation[i];
      const label = i === 0 ? ' [LEAD]' : '';
      console.log(`  Position ${i + 1}: ${r.name.padEnd(10)} (${r.speedRating.toFixed(1)} mph)${label}`);
    }
  } else {
    console.error(`Scheduling failed: ${result.errorMessage}`);
  }
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  main();
}
