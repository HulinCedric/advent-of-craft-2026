export const ROUTES = ['NORTH_ATLANTIC', 'ARCTIC_CIRCLE', 'SOUTH_PACIFIC'] as const;

export type Route = (typeof ROUTES)[number];
