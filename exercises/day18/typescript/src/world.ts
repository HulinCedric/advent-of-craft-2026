// The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
// Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.

export type Status = "ACTIVE" | "BRICKED";

export interface ChimneyRow {
  id: number;
  address: string;
  flue: string;
  status: Status;
  surveyedIn: number;
}

export interface RoofStop {
  route: string;
  seq: number;
  address: string;
  flue: string;
}

export interface World {
  chimneys: ChimneyRow[];
  stops: RoofStop[];
}

export const SEED = 20261224;
export const HOUSES = 200_000;

const CITIES = [
  "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork",
];

const STREETS = [
  "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
  "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
  "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
  "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
  "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
  "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close",
];

const FLUES = ["A", "B", "C"];

// mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
function mulberry32(seed: number): () => number {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

export function buildWorld(): World {
  const random = mulberry32(SEED);
  const chimneys: ChimneyRow[] = [];
  const doubleImport: ChimneyRow[] = [];
  const stops: RoofStop[] = [];
  const seqByRoute = new Map<string, number>();

  for (let house = 0; house < HOUSES; house++) {
    const city = CITIES[house % CITIES.length];
    const street = STREETS[Math.floor(house / CITIES.length) % STREETS.length];
    const number = Math.floor(house / (CITIES.length * STREETS.length)) + 1;
    const address = `${number} ${street}, ${city}`;

    const r = random();
    const flueCount = r < 0.008 ? 2 : r < 0.01 ? 3 : 1;

    for (let f = 0; f < flueCount; f++) {
      const flue = FLUES[f];
      const status: Status = random() < 0.2 ? "BRICKED" : "ACTIVE";
      const surveyedIn = 1990 + Math.floor(random() * 35);
      chimneys.push({ id: chimneys.length + 1, address, flue, status, surveyedIn });

      if (random() < 0.006) {
        doubleImport.push({ id: 0, address, flue, status, surveyedIn: 2009 });
      }

      const seq = (seqByRoute.get(city) ?? 0) + 1;
      seqByRoute.set(city, seq);
      stops.push({ route: city, seq, address, flue });
    }
  }

  for (const row of doubleImport) {
    chimneys.push({ ...row, id: chimneys.length + 1 });
  }

  return { chimneys, stops };
}
