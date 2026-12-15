import { pathToFileURL } from 'node:url';
import { formation, STANDARD_TEAM } from './reindeerScheduler.ts';

export function main(): void {
  console.log('=== Sleigh Formation ===');
  formation(STANDARD_TEAM).forEach((r, i) => {
    const label = i === 0 ? ' [LEAD]' : '';
    console.log(`  Position ${i + 1}: ${r.name.padEnd(10)} (${r.speed.toFixed(1)} mph)${label}`);
  });
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  main();
}
