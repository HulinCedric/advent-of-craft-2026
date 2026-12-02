// The Frost Golem: Alberon's simulation of the frost map. One move = one refactoring, played from this folder:
//
//   node golem.ts look                 look at the golem's size, between two moves
//   node golem.ts play 30              play your move, with your call (the size it will leave, here 30)
//   node golem.ts play 30 what you did the same, saying what you did (optional, for git log)
//   node golem.ts restart              new game: the starting code, three lives
//
// The golem's size is the total cognitive complexity of the code in src, measured by eslint-plugin-sonarjs
// (cognitive-complexity). A function at 6 or more is a frost shard. The golem is back to its normal size when no shard
// is left. Playing a move type-checks and runs the tests. Green: the move is kept (committed, with what it does in
// the message). Red, or code that does not compile: the simulated Great Frost cracks, the move is undone and you
// lose a life (the crack is kept in .golem, not in git). Nothing real is touched: a maintenance crew takes the moves
// on site afterwards.
//
// Plain TypeScript, run by Node 24 or later as it is (type stripping): no build step.

import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync, unlinkSync, writeFileSync } from 'node:fs';
import { join } from 'node:path';

const SHARD = 6;
const LIVES = 3;
const BAR_WIDTH = 25;

const STATE = '.golem';
const CRACK = 'crack.';
const CODE = ['src', 'test'];

const fancy = !process.env.GOLEM_ASCII;

type State = Map<string, string>;
type Run = { exit: number; out: string };
type MethodSize = { method: string; size: number };
type Field = { size: number; methods: MethodSize[] };

main(process.argv.slice(2));

function main(args: string[]): void {
  if (args.length === 0) {
    usage();
    return;
  }
  if (!existsSync('package.json') || !existsSync('src')) {
    say(`Run me from the exercise folder (the one with package.json): node golem.ts ${args.join(' ')}`);
    return;
  }
  if (!existsSync(join('node_modules', 'vitest'))) {
    say('Install the tools first, in this folder: npm install');
    return;
  }
  if (!gitIsReady()) {
    return;
  }
  const state = loadState();
  const [command, call, ...what] = args;
  if (command === 'look' && args.length === 1) {
    look(state);
  } else if (command === 'restart' && args.length === 1) {
    restart(state);
  } else if (command === 'play' && parseCall(call) !== null) {
    play(state, parseCall(call)!, describe(what));
  } else {
    usage();
  }
}

// ---------------------------------------------------------------- the three commands

function look(state: State): void {
  if (moveInProgress()) {
    say('You have a move in progress: the golem only shows its size between two moves.');
    say('Make your call and play it (node golem.ts play <size>), or undo it (git restore src test).');
    return;
  }
  say("Alberon's simulation. You look at the golem...");
  const compile = typeCheck();
  if (compile.exit !== 0) {
    say('The code does not compile. Check your clone, or start a new game: node golem.ts restart');
    printErrors(compile);
    return;
  }
  const field = readField();
  remember(state, field);
  show(field, state, null);
  if (isNormal(field)) {
    say(`     The golem is back to its normal size: no function is at ${SHARD} or more.`);
  }
  saveState(state);
}

function play(state: State, call: number, what: string): void {
  let lives = intOf(state, 'lives');
  if (lives === 0) {
    say("Game over: the simulated Great Frost is broken. 'node golem.ts restart' starts a new game.");
    return;
  }
  if (!moveInProgress()) {
    say('Nothing has changed in src/ or test/ since your last move. Make a move first.');
    return;
  }
  const moves = intOf(state, 'moves') + 1;
  state.set('moves', String(moves));
  say(`Move ${moves}, your call: ${call}...`);

  const compile = typeCheck();
  const tests = compile.exit === 0 ? runTests() : compile;
  if (tests.exit !== 0) {
    revert();
    lives--;
    state.set('lives', String(lives));
    state.set(`${CRACK}${moves}`, what === '' ? '(not described)' : what);
    say('CRACK! The tests are red: the simulated Great Frost cracked. Your move is undone. You lose a life.');
    printErrors(tests);
    showLast(state);
    if (lives === 0) {
      say('');
      say('GAME OVER. The simulated Great Frost is broken. Good thing it was a simulation.');
      say("Your moves are in 'git log' if you want to look back.");
      showCracks(state);
      say("'node golem.ts restart' starts a new game: the starting code, three lives.");
    }
    saveState(state);
    return;
  }

  commit(`frost golem: move ${moves} (call ${call})` + (what === '' ? '' : `: ${what}`));
  const field = readField();
  const before = state.has('lastSize') ? intOf(state, 'lastSize') : null;
  remember(state, field);
  show(field, state, before);
  judgeCall(state, call, before, field.size);
  if (isNormal(field)) {
    celebrate(state);
  }
  saveState(state);
}

function restart(state: State): void {
  const start = state.get('start')!;
  revert();
  for (const added of lines(git('diff', '--name-only', '--diff-filter=A', start, 'HEAD', '--', ...CODE).out)) {
    const path = join(gitRoot(), added);
    if (existsSync(path)) {
      unlinkSync(path);
    }
  }
  git('checkout', '-q', start, '--', ...CODE);
  if (moveInProgress()) {
    commit('frost golem: new game');
  }
  state.set('lives', String(LIVES));
  state.set('moves', '0');
  state.set('perfect', '0');
  state.delete('lastSize');
  for (const key of [...state.keys()].filter((key) => key.startsWith(CRACK))) {
    state.delete(key);
  }
  saveState(state);
  say('New game: the starting code is back, and so are your three lives.');
  look(state);
}

// ---------------------------------------------------------------- the field

// Every function above 0, the biggest first (a function at 0 is not reported).
function readField(): Field {
  const run = tool(['eslint', 'bin', 'eslint.js'], ['src', '--format', 'json'], { GOLEM_RULES: 'size' });
  const methods: MethodSize[] = [];
  let report: { filePath: string; messages: { ruleId: string; line: number; column: number; message: string }[] }[];
  try {
    report = JSON.parse(run.out);
  } catch {
    report = [];
  }
  for (const file of report) {
    for (const message of file.messages) {
      const score = /from (\d+)/.exec(message.message);
      if (message.ruleId !== 'sonarjs/cognitive-complexity' || score === null) {
        continue;
      }
      methods.push({ method: functionAt(file.filePath, message.line, message.column), size: Number(score[1]) });
    }
  }
  methods.sort((a, b) => b.size - a.size);
  return { size: methods.reduce((total, method) => total + method.size, 0), methods };
}

function functionAt(file: string, line: number, column: number): string {
  const text = readFileSync(file, 'utf8').split(/\r?\n/)[line - 1] ?? '';
  return /^[\w$]+/.exec(text.slice(column - 1))?.[0] ?? `${file.split(/[\\/]/).pop()}:${line}`;
}

function isNormal(field: Field): boolean {
  return !field.methods.some((method) => method.size >= SHARD);
}

function show(field: Field, state: State, before: number | null): void {
  say(sizeLine(field.size, state, before));
  const width = Math.max(0, ...field.methods.map((method) => method.method.length)) + 2;
  for (const method of field.methods) {
    const shard = method.size >= SHARD;
    const mark = shard ? (fancy ? '     ✶ ' : '     + ') : '       ';
    say(mark + `${method.method}()`.padEnd(width) + `  ${pad(method.size, 3)}` + (shard ? '   frost shard' : ''));
  }
}

function sizeLine(size: number, state: State, before: number | null): string {
  const max = Math.max(1, intOf(state, 'maxSize'));
  const filled = Math.round((size * BAR_WIDTH) / max);
  let line = (fancy ? '  ❄  ' : '  *  ') + 'FROST GOLEM   size '
    + (fancy ? '█' : '#').repeat(Math.max(0, filled))
    + (fancy ? '░' : '.').repeat(Math.max(0, BAR_WIDTH - filled))
    + `  ${pad(size, 3)}`;
  if (before !== null) {
    const change = size - before;
    line += change === 0 ? '      ' : `  ${pad((change > 0 ? '+' : '') + change, 4)}`;
  }
  return line + '   lives ' + livesLeft(intOf(state, 'lives'));
}

function judgeCall(state: State, call: number, before: number | null, size: number): void {
  if (call !== size) {
    say(`     Your call: ${call}. The size is ${size}.`);
  } else if (before === null) {
    say('     Right call, but nobody saw the size before this move: look first, next time.');
  } else if (before === size) {
    say('     Right call, but the size did not change: no perfect call.');
  } else {
    state.set('perfect', String(intOf(state, 'perfect') + 1));
    say((fancy ? '     ❄ ' : '     ! ') + 'PERFECT CALL!');
  }
}

function celebrate(state: State): void {
  const perfect = intOf(state, 'perfect');
  say('');
  say('IN THE SIMULATION, THE GOLEM IS BACK TO ITS NORMAL SIZE.');
  say('Your moves are ready for the maintenance crew, who will take them on site, to the golem and the pumps.');
  say(`You made it with ${livesLeft(intOf(state, 'lives'))} and ${perfect} perfect call${perfect === 1 ? '' : 's'}.`);
  say("Check it: 'npm run gate' is green. Then look back with 'git log': which move counted most, and why?");
  showCracks(state);
}

function showCracks(state: State): void {
  const cracks = [...state.entries()]
    .filter(([key]) => key.startsWith(CRACK))
    .map(([key, what]) => ({ move: Number(key.slice(CRACK.length)), what }))
    .sort((a, b) => a.move - b.move);
  if (cracks.length === 0) {
    return;
  }
  say("The moves that cracked the Great Frost (undone, so not in 'git log'):");
  for (const { move, what } of cracks) {
    say(`     move ${move}: ${what}`);
  }
}

function showLast(state: State): void {
  say(state.has('lastSize')
    ? sizeLine(intOf(state, 'lastSize'), state, null)
    : '     lives ' + livesLeft(intOf(state, 'lives')));
}

function livesLeft(left: number): string {
  const full = fancy ? '♥' : '<3 ';
  const lost = fancy ? '♡' : '-- ';
  return (full.repeat(left) + lost.repeat(LIVES - left)).trim();
}

function remember(state: State, field: Field): void {
  state.set('lastSize', String(field.size));
  state.set('maxSize', String(Math.max(intOf(state, 'maxSize'), field.size)));
}

// ---------------------------------------------------------------- git, the referee

function gitIsReady(): boolean {
  if (git('rev-parse', '--is-inside-work-tree').exit !== 0) {
    say('The golem needs git to keep score. In this folder: git init, git add ., git commit -m start');
    return false;
  }
  if (git('rev-parse', '--verify', '-q', 'HEAD').exit !== 0) {
    say('Commit the starting code first: git add . && git commit -m start');
    return false;
  }
  return true;
}

function moveInProgress(): boolean {
  return git('status', '--porcelain', '--', ...CODE).out.trim() !== '';
}

function revert(): void {
  git('reset', '-q', '--', ...CODE);
  git('checkout', '-q', 'HEAD', '--', ...CODE);
  git('clean', '-fdq', '--', ...CODE);
}

function commit(message: string): void {
  git('add', '-A', '--', ...CODE);
  const identity = git('config', 'user.email').out.trim() === ''
    ? ['-c', 'user.name=Frost Golem', '-c', 'user.email=golem@xmas.town']
    : [];
  const run = git(...identity, 'commit', '-q', '--no-verify', '-m', message, '--', ...CODE);
  if (run.exit !== 0) {
    say('git could not commit the move:');
    say(run.out);
  }
}

function gitRoot(): string {
  return git('rev-parse', '--show-toplevel').out.trim();
}

function git(...args: string[]): Run {
  return exec('git', args);
}

// ---------------------------------------------------------------- the tools (run by node, no shell)

function typeCheck(): Run {
  return tool(['typescript', 'bin', 'tsc'], []);
}

function runTests(): Run {
  return tool(['vitest', 'vitest.mjs'], ['run'], { NO_COLOR: '1', FORCE_COLOR: '0' });
}

function tool(script: string[], args: string[], env: Record<string, string> = {}): Run {
  return exec(process.execPath, [join('node_modules', ...script), ...args], env);
}

function printErrors(run: Run): void {
  const errors = lines(run.out)
    .map((line) => line.trim())
    .filter((line) => /error TS\d+/.test(line) || /^FAIL\s/.test(line)
      || /^(AssertionError|TypeError|RangeError|ReferenceError|Error):/.test(line))
    .filter((line, index, all) => all.indexOf(line) === index)
    .slice(0, 6);
  for (const error of errors) {
    say('     ' + error);
  }
}

// ---------------------------------------------------------------- plumbing

function exec(program: string, args: string[], env: Record<string, string> = {}): Run {
  const result = spawnSync(program, args, {
    encoding: 'utf8',
    env: { ...process.env, ...env },
    maxBuffer: 64 * 1024 * 1024,
  });
  if (result.error) {
    return { exit: 127, out: `Cannot run program ${program}: ${result.error.message}` };
  }
  return { exit: result.status ?? 1, out: (result.stdout ?? '') + (result.stderr ?? '') };
}

function lines(text: string): string[] {
  return text.split(/\r?\n/).filter((line) => line.trim() !== '');
}

function loadState(): State {
  const state: State = new Map();
  if (existsSync(STATE)) {
    for (const line of readFileSync(STATE, 'utf8').split(/\r?\n/)) {
      const at = line.indexOf('=');
      if (at > 0 && !line.startsWith('#')) {
        state.set(line.slice(0, at).trim(), line.slice(at + 1).trim());
      }
    }
  }
  for (const [key, value] of [['lives', String(LIVES)], ['moves', '0'], ['perfect', '0'], ['maxSize', '0']]) {
    if (!state.has(key)) {
      state.set(key, value);
    }
  }
  if (!state.has('start')) {
    state.set('start', git('rev-parse', 'HEAD').out.trim());
  }
  return state;
}

function saveState(state: State): void {
  const content = ['# The Frost Golem: your game, on this machine only', ...[...state].map(([k, v]) => `${k}=${v}`)];
  writeFileSync(STATE, content.join('\n') + '\n');
}

function intOf(state: State, key: string): number {
  return Number(state.get(key) ?? '0');
}

function parseCall(arg: string | undefined): number | null {
  return arg !== undefined && /^\d+$/.test(arg) ? Number(arg) : null;
}

// What the move does, in the player's words: one line, for the commit message and the .golem file.
function describe(words: string[]): string {
  return words.join(' ').replace(/\s+/g, ' ').trim();
}

function pad(value: number | string, width: number): string {
  return String(value).padStart(width);
}

function usage(): void {
  say('The Frost Golem');
  say("  node golem.ts look        look at the golem's size, between two moves");
  say('  node golem.ts play <n> [what you did]');
  say('                            play your move, with your call: the size it will leave');
  say("                            (what you did is optional: it goes in the move's commit)");
  say('  node golem.ts restart     new game: the starting code, three lives');
}

function say(line: string): void {
  console.log(line);
}
