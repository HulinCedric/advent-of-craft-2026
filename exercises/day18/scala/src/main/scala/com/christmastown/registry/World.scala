// The world as it is tonight: every house, every flue on its roof, and the registry rows that describe them.
// Deterministic on purpose: the same seed always gives the same world, so the registry can be rebuilt exactly.
package com.christmastown.registry

import scala.collection.mutable

case class ChimneyRow(id: Long, address: String, flue: String, status: String, surveyedIn: Int)

case class RoofStop(route: String, seq: Int, address: String, flue: String)

case class World(chimneys: Vector[ChimneyRow], stops: Vector[RoofStop])

object World:
  val Seed: Int = 20261224
  val Houses: Int = 200_000

  private val Cities = Vector(
    "Bergen", "Lyon", "Quebec", "Krakow", "Porto", "Tromso", "Ghent", "Salzburg", "Tallinn", "Cork"
  )

  private val Streets = Vector(
    "Elm Street", "Fjord Lane", "Rue des Lilas", "Maple Avenue", "Birch Road", "Harbour Way", "Mill Street",
    "Church Lane", "Station Road", "Orchard Close", "Pine Hill", "Rue du Four", "Market Square", "Bridge Street",
    "Linden Allee", "Holly Row", "Kings Road", "Snow Lane", "Cedar Court", "Willow Walk", "High Street",
    "Lantern Alley", "Rue de la Gare", "Fir Crescent", "Brook Street", "Chapel Row", "Garden Terrace",
    "Bell Street", "North Road", "Quay Street", "Ivy Lane", "Hazel Drive", "Spruce Way", "Rue Haute",
    "Castle Hill", "Frost Avenue", "Candle Street", "Reindeer Road", "Sleigh Bell Lane", "Mistletoe Close"
  )

  private val Flues = Vector("A", "B", "C")

  // mulberry32: small, fast and identical in every stack (32-bit integer arithmetic).
  private def mulberry32(seed: Int): () => Double =
    var a = seed
    () =>
      a += 0x6d2b79f5
      var t = a
      t = (t ^ (t >>> 15)) * (t | 1)
      t ^= t + (t ^ (t >>> 7)) * (t | 61)
      Integer.toUnsignedLong(t ^ (t >>> 14)).toDouble / 4294967296.0

  def build(): World =
    val random = mulberry32(Seed)
    val chimneys = Vector.newBuilder[ChimneyRow]
    val doubleImport = Vector.newBuilder[ChimneyRow]
    val stops = Vector.newBuilder[RoofStop]
    val seqByRoute = mutable.Map.empty[String, Int].withDefaultValue(0)
    var nextId = 1L

    for house <- 0 until Houses do
      val city = Cities(house % Cities.size)
      val street = Streets((house / Cities.size) % Streets.size)
      val number = house / (Cities.size * Streets.size) + 1
      val address = s"$number $street, $city"

      val r = random()
      val flueCount = if r < 0.008 then 2 else if r < 0.01 then 3 else 1

      for flue <- Flues.take(flueCount) do
        val status = if random() < 0.2 then "BRICKED" else "ACTIVE"
        val surveyedIn = 1990 + math.floor(random() * 35).toInt
        chimneys += ChimneyRow(nextId, address, flue, status, surveyedIn)
        nextId += 1

        if random() < 0.006 then doubleImport += ChimneyRow(0, address, flue, status, 2009)

        seqByRoute(city) += 1
        stops += RoofStop(city, seqByRoute(city), address, flue)

    for row <- doubleImport.result() do
      chimneys += row.copy(id = nextId)
      nextId += 1

    World(chimneys.result(), stops.result())
