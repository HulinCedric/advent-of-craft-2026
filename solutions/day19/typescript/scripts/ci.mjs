// Runs the tests the way the pipeline does: CI=true, a fresh server started with `npm start`, one worker.
import { spawnSync } from "node:child_process";

const run = spawnSync("npx", ["playwright", "test", ...process.argv.slice(2)], {
  stdio: "inherit",
  shell: true,
  env: { ...process.env, CI: "true" },
});

process.exit(run.status ?? 1);
