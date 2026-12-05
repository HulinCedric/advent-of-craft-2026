import { runRation } from "./rationCli.js";

process.exitCode = runRation(process.argv.slice(2), line => console.log(line));
