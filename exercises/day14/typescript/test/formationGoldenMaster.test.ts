import { existsSync, readFileSync, rmSync, writeFileSync } from 'node:fs';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { main } from '../src/main.ts';

const approvedFile = new URL('./formation.approved.txt', import.meta.url);
const receivedFile = new URL('./formation.received.txt', import.meta.url);

function runMain(): string {
  const lines: string[] = [];
  vi.spyOn(console, 'log').mockImplementation((line: string) => {
    lines.push(line);
  });
  main();
  return lines.map((line) => `${line}\n`).join('');
}

describe('Formation golden master', () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('main prints the approved formation', () => {
    const received = runMain();
    const approved = readFileSync(approvedFile, 'utf8').replace(/\r\n/g, '\n');
    if (approved !== received) {
      writeFileSync(receivedFile, received, 'utf8');
    } else if (existsSync(receivedFile)) {
      rmSync(receivedFile);
    }
    expect(received).toBe(approved);
  });
});
