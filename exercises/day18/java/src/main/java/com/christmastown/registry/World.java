package com.christmastown.registry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
 * Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
 */
public record World(List<Chimney> chimneys, List<RoofStop> stops) {

    public enum Status { ACTIVE, BRICKED }

    public record Chimney(int id, String address, String flue, Status status, int surveyedIn) {
    }

    public record RoofStop(String route, int seq, String address, String flue) {
    }

    public static final int SEED = 20261224;
    public static final int HOUSES = 200_000;

    private static final List<String> CITIES = List.of(
            "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork");

    private static final List<String> STREETS = List.of(
            "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
            "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
            "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
            "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
            "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
            "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close");

    private static final List<String> FLUES = List.of("A", "B", "C");

    /** mulberry32: small, fast and identical in every stack (32-bit integer arithmetic). */
    private static final class Mulberry32 {
        private int state;

        Mulberry32(int seed) {
            this.state = seed;
        }

        double next() {
            state += 0x6D2B79F5;
            int t = state;
            t = (t ^ (t >>> 15)) * (t | 1);
            t ^= t + (t ^ (t >>> 7)) * (t | 61);
            return Integer.toUnsignedLong(t ^ (t >>> 14)) / 4294967296.0;
        }
    }

    public static World build() {
        var random = new Mulberry32(SEED);
        var chimneys = new ArrayList<Chimney>();
        var doubleImport = new ArrayList<Chimney>();
        var stops = new ArrayList<RoofStop>();
        Map<String, Integer> seqByRoute = new HashMap<>();

        for (int house = 0; house < HOUSES; house++) {
            String city = CITIES.get(house % CITIES.size());
            String street = STREETS.get(house / CITIES.size() % STREETS.size());
            int number = house / (CITIES.size() * STREETS.size()) + 1;
            String address = number + " " + street + ", " + city;

            double r = random.next();
            int flueCount = r < 0.008 ? 2 : r < 0.01 ? 3 : 1;

            for (int f = 0; f < flueCount; f++) {
                String flue = FLUES.get(f);
                Status status = random.next() < 0.2 ? Status.BRICKED : Status.ACTIVE;
                int surveyedIn = 1990 + (int) (random.next() * 35);
                chimneys.add(new Chimney(chimneys.size() + 1, address, flue, status, surveyedIn));

                if (random.next() < 0.006) {
                    doubleImport.add(new Chimney(0, address, flue, status, 2009));
                }

                int seq = seqByRoute.merge(city, 1, Integer::sum);
                stops.add(new RoofStop(city, seq, address, flue));
            }
        }

        for (Chimney row : doubleImport) {
            chimneys.add(new Chimney(chimneys.size() + 1, row.address(), row.flue(), row.status(), row.surveyedIn()));
        }

        return new World(List.copyOf(chimneys), List.copyOf(stops));
    }
}
