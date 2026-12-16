import { existsSync, readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";

export function resource(name: string): string | undefined {
  const file = fileURLToPath(new URL(`../resources/${name.replace(/^\//, "")}`, import.meta.url));
  return existsSync(file) ? readFileSync(file, "utf8") : undefined;
}
