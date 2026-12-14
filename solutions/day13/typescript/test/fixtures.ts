export const NOW = new Date("2026-12-13T18:00:00Z");

export const hoursAgo = (hours: number, plusMinutes = 0): Date =>
  new Date(NOW.getTime() - hours * 60 * 60 * 1000 + plusMinutes * 60 * 1000);
