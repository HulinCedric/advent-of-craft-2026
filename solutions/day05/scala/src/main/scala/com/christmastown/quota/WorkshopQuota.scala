package com.christmastown.quota

object WorkshopQuota:

  private val Quota = 50

  def workshopsUnderQuota(adjustments: List[Adjustment]): List[String] =
    adjustments
      .groupMapReduce(_.workshop)(_.units)(_ + _)
      .filter((_, total) => total < Quota)
      .keys
      .toList
      .sorted
