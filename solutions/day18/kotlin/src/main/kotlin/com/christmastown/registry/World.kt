// The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
// Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
package com.christmastown.registry

enum class Status { ACTIVE, BRICKED }

data class ChimneyRow(val id: Int, val address: String, val flue: String, val status: Status, val surveyedIn: Int)

data class RoofStop(val route: String, val seq: Int, val address: String, val flue: String)

data class World(val chimneys: List<ChimneyRow>, val stops: List<RoofStop>)

const val SEED = 20261224
const val HOUSES = 200_000

private val CITIES = listOf(
    "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork",
)

private val STREETS = listOf(
    "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
    "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
    "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
    "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
    "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
    "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close",
)

private val FLUES = listOf("A", "B", "C")

// mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
private fun mulberry32(seed: Int): () -> Double {
    var a = seed
    return {
        a += 0x6d2b79f5
        var t = a
        t = (t xor (t ushr 15)) * (t or 1)
        t = t xor (t + (t xor (t ushr 7)) * (t or 61))
        ((t xor (t ushr 14)).toLong() and 0xffffffffL) / 4294967296.0
    }
}

fun buildWorld(): World {
    val random = mulberry32(SEED)
    val chimneys = mutableListOf<ChimneyRow>()
    val doubleImport = mutableListOf<ChimneyRow>()
    val stops = mutableListOf<RoofStop>()
    val seqByRoute = mutableMapOf<String, Int>()

    for (house in 0 until HOUSES) {
        val city = CITIES[house % CITIES.size]
        val street = STREETS[house / CITIES.size % STREETS.size]
        val number = house / (CITIES.size * STREETS.size) + 1
        val address = "$number $street, $city"

        val r = random()
        val flueCount = if (r < 0.008) 2 else if (r < 0.01) 3 else 1

        for (f in 0 until flueCount) {
            val flue = FLUES[f]
            val status = if (random() < 0.2) Status.BRICKED else Status.ACTIVE
            val surveyedIn = 1990 + (random() * 35).toInt()
            chimneys += ChimneyRow(chimneys.size + 1, address, flue, status, surveyedIn)

            if (random() < 0.006) {
                doubleImport += ChimneyRow(0, address, flue, status, surveyedIn = 2009)
            }

            val seq = seqByRoute.getOrDefault(city, 0) + 1
            seqByRoute[city] = seq
            stops += RoofStop(city, seq, address, flue)
        }
    }

    for (row in doubleImport) {
        chimneys += row.copy(id = chimneys.size + 1)
    }

    return World(chimneys, stops)
}
