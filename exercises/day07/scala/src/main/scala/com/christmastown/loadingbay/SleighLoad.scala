package com.christmastown.loadingbay

object SleighLoad:

  def printLoad(gifts: List[Gift]): Unit =
    var total = 0.0
    for g <- gifts do
      total += g.kg
      println(g.name + " " + g.kg + "kg")
    if total > 500 then println("OVERLOAD")
    else println("OK " + total)
