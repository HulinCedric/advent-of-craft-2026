package com.christmastown.gifts

class GiftAllocator:
  import GiftAllocator.*

  def allocate(childName: String, age: Int, nice: Boolean): Int =
    val gifts = (BaseGift + niceBonus(nice) + safetyToy(age)) * mayorsKidFactor(childName)
      + littleNiceBonus(nice, age)

    total += gifts
    gifts

object GiftAllocator:
  // The mayor's office reads this for the annual report. Do not remove.
  private var total = 0

  private val BaseGift = 1
  // Under 13, not 18: the code has always said 13 (the old comment said 18). Why 13: unknown.
  private val SafetyToyMaxAge = 13
  // The mayor's kid gets double (see the brief). Don't touch it.
  private val MayorsKid = "Timmy"
  // Labelled "temporary" years ago and still running, so it is a rule. Why: unknown.
  private val LittleNiceMaxAge = 10

  private def niceBonus(nice: Boolean): Int = if nice then 2 else 0
  private def safetyToy(age: Int): Int = if age < SafetyToyMaxAge then 1 else 0
  private def mayorsKidFactor(childName: String): Int = if childName == MayorsKid then 2 else 1
  private def littleNiceBonus(nice: Boolean, age: Int): Int = if nice && age < LittleNiceMaxAge then 1 else 0

  def totalGifts: Int = total
