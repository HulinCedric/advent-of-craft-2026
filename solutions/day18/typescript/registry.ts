// The Chimney Registry command line.
//   node registry.ts seed                                rebuild last night's registry and tonight's routes in data/
//   node registry.ts tidy [--dry-run] [--rules <file>]   apply the rules of tidy-rules.sql
//   node registry.ts undo [<run>]                        bring back the rows of one tidy run (default: the latest)
//   node registry.ts verify [--restore-check]            replay tonight's sleigh routes
import { openRegistry, registryFile } from "./src/db.ts";
import { seed } from "./src/seed.ts";
import { tidy, undoTidy } from "./src/tidy.ts";
import { replayRoutes, restoreCheck } from "./src/verify.ts";

function option(args: string[], name: string): string | undefined {
  const i = args.indexOf(name);
  return i >= 0 ? args[i + 1] : undefined;
}

function main(args: string[]): number {
  const [command, ...rest] = args;
  switch (command) {
    case "seed":
      seed();
      return 0;
    case "tidy": {
      const db = openRegistry();
      tidy(db, option(rest, "--rules") ?? "tidy-rules.sql", rest.includes("--dry-run"));
      db.close();
      return 0;
    }
    case "undo": {
      const db = openRegistry();
      undoTidy(db, rest[0]);
      db.close();
      return 0;
    }
    case "verify": {
      const db = openRegistry();
      const routesOk = replayRoutes(db);
      db.close();
      const restorable = rest.includes("--restore-check") ? restoreCheck(registryFile()) : true;
      return routesOk && restorable ? 0 : 1;
    }
    default:
      console.log(
        "usage: node registry.ts seed | tidy [--dry-run] [--rules <file>] | undo [<run>] | verify [--restore-check]",
      );
      return command ? 1 : 0;
  }
}

try {
  process.exitCode = main(process.argv.slice(2));
} catch (e) {
  console.error((e as Error).message);
  process.exitCode = 1;
}
