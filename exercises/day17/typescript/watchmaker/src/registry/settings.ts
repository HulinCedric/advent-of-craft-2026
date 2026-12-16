import { resource } from "./resources.js";

const ISO_DURATION = /^PT(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?$/;

export class Settings {
  static readonly FILE = "watchmaker.properties";

  private constructor(private readonly values: Map<string, string>) {}

  static load(): Settings {
    const text = resource(Settings.FILE);
    if (text === undefined) throw new Error(`Missing ${Settings.FILE} in the resources`);
    const values = new Map<string, string>();
    for (const raw of text.split(/\r?\n/)) {
      const line = raw.trim();
      if (!line || line.startsWith("#") || !line.includes("=")) continue;
      const at = line.indexOf("=");
      values.set(line.slice(0, at).trim(), line.slice(at + 1).trim());
    }
    return new Settings(values);
  }

  durationMs(key: string): number {
    const match = ISO_DURATION.exec(this.text(key));
    if (!match || match.slice(1).every((part) => part === undefined)) {
      throw new Error(`Not an ISO-8601 duration: ${this.text(key)}`);
    }
    const [hours, minutes, seconds] = match.slice(1).map((part) => Number(part ?? 0));
    return ((hours * 60 + minutes) * 60 + seconds) * 1000;
  }

  flag(key: string): boolean {
    return this.text(key).toLowerCase() === "true";
  }

  number(key: string): number {
    const value = Number.parseInt(this.text(key), 10);
    if (Number.isNaN(value)) throw new Error(`Not a number: ${key}`);
    return value;
  }

  text(key: string): string {
    const value = this.values.get(key);
    if (value === undefined || !value.trim()) throw new Error(`No setting ${key}`);
    return value.trim();
  }
}
