package com.christmastown.loadingbay

object SleighLoad:

  val LimitPerReindeerKg = 100.0

  def totalWeight(gifts: List[Gift]): Double = gifts.map(_.kg).sum

  def isOverloaded(totalKg: Double, reindeerCount: Int): Boolean =
    totalKg > LimitPerReindeerKg * reindeerCount

  def printLoad(gifts: List[Gift], reindeerCount: Int): Unit =
    gifts.foreach(g => println(g.name + " " + g.kg + "kg"))

    val total = totalWeight(gifts)

    val verdict = if isOverloaded(total, reindeerCount) then "OVERLOAD" else "OK " + total

    println(verdict)
