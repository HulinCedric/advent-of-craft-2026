package com.christmastown.loadingbay

import java.io.ByteArrayOutputStream

class SleighLoadSuite extends munit.FunSuite:

  private def capture(gifts: List[Gift]): String =
    val buffer = ByteArrayOutputStream()
    Console.withOut(buffer)(SleighLoad.printLoad(gifts))
    buffer.toString.replace("\r\n", "\n")

  test("lists each gift then reports OK"):
    val out = capture(List(Gift("train", 2.5), Gift("bike", 12)))

    assertEquals(out, "train 2.5kg\nbike 12.0kg\nOK 14.5\n")

  test("reports overload above the limit"):
    val out = capture(List(Gift("piano", 300), Gift("anvil", 201)))

    assertEquals(out, "piano 300.0kg\nanvil 201.0kg\nOVERLOAD\n")

  test("exactly the limit is still ok"):
    val out = capture(List(Gift("piano", 500)))

    assertEquals(out, "piano 500.0kg\nOK 500.0\n")
