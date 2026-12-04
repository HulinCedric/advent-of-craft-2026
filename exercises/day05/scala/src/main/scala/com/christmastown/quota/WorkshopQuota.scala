package com.christmastown.quota

import scala.collection.mutable.ListBuffer

object WorkshopQuota:

  def workshopsUnderQuota(adjustments: List[Adjustment]): List[String] =
    val under = ListBuffer[String]()
    for a <- adjustments do
      if a.units < 50 then under += a.workshop
    under.toList
