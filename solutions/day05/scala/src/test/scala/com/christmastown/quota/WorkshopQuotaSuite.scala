package com.christmastown.quota

import com.christmastown.quota.WorkshopQuota.workshopsUnderQuota

class WorkshopQuotaSuite extends munit.FunSuite:

  private def adj(workshop: String, units: Int) = Adjustment(workshop, units)

  test("a workshop that produced less than fifty units is under quota"):
    assertEquals(workshopsUnderQuota(List(adj("Doll Shop", 30))), List("Doll Shop"))

  test("a workshop that produced fifty units is not under quota"):
    assertEquals(workshopsUnderQuota(List(adj("Doll Shop", 50))), List.empty[String])

  test("workshops under quota come out sorted by name"):
    val result = workshopsUnderQuota(List(adj("Train Shop", 10), adj("Doll Shop", 20), adj("Kite Shop", 30)))

    assertEquals(result, List("Doll Shop", "Kite Shop", "Train Shop"))

  test("adjustments of the same workshop are added up, returns included"):
    val result = workshopsUnderQuota(List(adj("Train Shop", 30), adj("Kite Shop", 60), adj("Train Shop", 30), adj("Kite Shop", -25)))

    assertEquals(result, List("Kite Shop"))
