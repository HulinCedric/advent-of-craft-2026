package com.christmastown.loadingbay

import java.io.ByteArrayOutputStream

class SleighLoadSuite extends munit.FunSuite:

  private val FiveReindeer = 5

  private def capture(gifts: List[Gift], reindeerCount: Int): String =
    val buffer = ByteArrayOutputStream()
    Console.withOut(buffer)(SleighLoad.printLoad(gifts, reindeerCount))
    buffer.toString.replace("\r\n", "\n")

  test("lists each gift then reports OK"):
    val out = capture(List(Gift("train", 2.5), Gift("bike", 12)), FiveReindeer)

    assertEquals(out, "train 2.5kg\nbike 12.0kg\nOK 14.5\n")

  test("reports overload above the limit"):
    val out = capture(List(Gift("piano", 300), Gift("anvil", 201)), FiveReindeer)

    assertEquals(out, "piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n")

  test("exactly the limit is still ok"):
    val out = capture(List(Gift("piano", 500)), FiveReindeer)

    assertEquals(out, "piano 500.0kg\nOK 500.0\n")

  test("the limit grows with the team"):
    val out = capture(List(Gift("piano", 600)), 9)

    assertEquals(out, "piano 600.0kg\nOK 600.0\n")

  test("a small team overloads sooner"):
    val out = capture(List(Gift("piano", 400)), 3)

    assertEquals(out, "piano 400.0kg\nOVERLOAD\n")
