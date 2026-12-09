# Sleigh Dispatch (TypeScript)

**Requires:** Node.js 22+

Install, then run the tests:

```bash
npm install
npm test
```

Tests and the coverage report:

```bash
npm run coverage
```

Undo a change to the dispatcher (`git diff src` should be empty when you are done):

```bash
git checkout -- src
```

A small commit of your test changes each time you think you have killed a mutant gives you a checkpoint to come back to.

The mutation report (StrykerJS). The console prints each survivor as `[Survived]` with its diff, then a score table;
the HTML report is in `reports/mutation/mutation.html`:

```bash
npm run mutation
```

The dispatcher lives in `src/sleighDispatcher.ts`, its tests in `test/sleighDispatcher.test.ts` (Vitest, `vi.fn()` mocks).
