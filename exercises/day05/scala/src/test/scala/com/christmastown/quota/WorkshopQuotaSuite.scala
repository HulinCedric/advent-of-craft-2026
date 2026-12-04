package com.christmastown.quota

import com.christmastown.quota.WorkshopQuota.workshopsUnderQuota

class WorkshopQuotaSuite extends munit.FunSuite:

  private def adj(workshop: String, units: Int) = Adjustment(workshop, units)

  test("a workshop that produced less than fifty units is under quota"):
    assertEquals(workshopsUnderQuota(List(adj("Doll Shop", 30))), List("Doll Shop"))

  test("a workshop that produced fifty units is not under quota"):
    assertEquals(workshopsUnderQuota(List(adj("Doll Shop", 50))), List.empty[String])

  // TODO: scenario - workshops under quota come out sorted by name: Train Shop 10, Doll Shop 20, Kite Shop 30 -> Doll Shop, Kite Shop, Train Shop
  // TODO: scenario - adjustments of the same workshop are added up, returns (negative units) included: Train Shop 30, Kite Shop 60, Train Shop 30, Kite Shop -25 -> Kite Shop
