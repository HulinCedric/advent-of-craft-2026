package com.christmastown.gifts

/** Approval test: the allocator's behavior must match the approved baseline
  * (GiftAllocatorApprovalSuite.allocation_matches_approved_baseline.approved.txt, next to this file).
  *
  * The baseline was captured from the LEGACY code before the refactor. If this
  * test fails, you changed behavior, even if the change "looks like a fix."
  */
class GiftAllocatorApprovalSuite extends ApprovalSuite:

  private val allocator = GiftAllocator()

  private def line(name: String, age: Int, nice: Boolean): String =
    s"$name,$age,$nice -> ${allocator.allocate(name, age, nice)}\n"

  test("allocation matches approved baseline") {
    val report = StringBuilder()

    report ++= line("Carol", 20, false) // base: naughty adult
    report ++= line("Alice", 20, true) // nice: +2
    report ++= line("Carol", 12, false) // under 13: +1
    report ++= line("Carol", 13, false) // 13: no bonus (the comment says 18)
    report ++= line("Timmy", 20, false) // Timmy: doubled
    report ++= line("Timmy", 8, true) // doubled BEFORE the little-nice bonus
    report ++= line("Emma", 8, true) // nice and under 10: +1
    report ++= line("Emma", 12, true) // ...and nice at 12
    report ++= s"TOTAL|${GiftAllocator.totalGifts}\n"

    verify(report.toString)
  }
