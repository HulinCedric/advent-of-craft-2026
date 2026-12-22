import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";

describe("architecture", () => {
  it("keeps the dashboard domain isolated from water distribution", () => {
    const directory = join(process.cwd(), "src", "dashboard", "domain");
    const imports = importsFrom(sourceFiles(directory));

    expect(imports.some((path) =>
      path.startsWith("../../domain")
      || path.startsWith("../../application")
      || path.startsWith("../../api")
      || path.startsWith("../../infrastructure"),
    )).toBe(false);
  });

  it("keeps water distribution independent of the dashboard domain", () => {
    const root = join(process.cwd(), "src");
    const waterFiles = [
      ...sourceFiles(join(root, "domain")),
      ...sourceFiles(join(root, "application")),
      ...sourceFiles(join(root, "api")),
      ...sourceFiles(join(root, "infrastructure")),
    ];

    expect(importsFrom(waterFiles).some((path) =>
      path.includes("../dashboard/domain")
      || path.includes("../../dashboard/domain"),
    )).toBe(false);
  });
});

function sourceFiles(directory: string): string[] {
  return readdirSync(directory, { withFileTypes: true }).flatMap((entry) => {
    const path = join(directory, entry.name);
    if (entry.isDirectory()) {
      return sourceFiles(path);
    }
    return entry.isFile() && entry.name.endsWith(".ts") ? [path] : [];
  });
}

function importsFrom(files: readonly string[]): string[] {
  const moduleSpecifier = /\b(?:from\s*|import\s*\(\s*|require\s*\(\s*)["']([^"']+)["']/g;
  return files.flatMap((file) =>
    Array.from(readFileSync(file, "utf8").matchAll(moduleSpecifier), (match) => match[1]),
  );
}
