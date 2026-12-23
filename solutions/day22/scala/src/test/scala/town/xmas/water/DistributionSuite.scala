package town.xmas.water

class DistributionSuite extends munit.FunSuite:

  test("everyone is served when the reservoir is full") {
    val night = Distribution.distribute(
      10_000,
      List(
        AllocationProposal(Consumer.Homes, 1_200, Priority.High),
        AllocationProposal(Consumer.Repairs, 500, Priority.Normal),
        AllocationProposal(Consumer.Factory, 1_300, Priority.Normal)
      )
    )

    assertEquals(night.delivered(Consumer.Homes), 1_200)
    assertEquals(night.delivered(Consumer.Repairs), 500)
    assertEquals(night.delivered(Consumer.Factory), 1_300)
    assertEquals(night.remainingLitres, 7_000)
  }

  test("higher priority is served first") {
    val night = Distribution.distribute(
      4_000,
      List(
        AllocationProposal(Consumer.Factory, 3_000, Priority.Low),
        AllocationProposal(Consumer.Homes, 3_000, Priority.Critical)
      )
    )

    assertEquals(night.delivered(Consumer.Homes), 3_000)
    assertEquals(night.delivered(Consumer.Factory), 1_000)
  }

  test("a shortage is shared in proportion to the requests") {
    val night = Distribution.distribute(
      3_000,
      List(
        AllocationProposal(Consumer.Homes, 2_000, Priority.Normal),
        AllocationProposal(Consumer.Repairs, 4_000, Priority.Normal)
      )
    )

    assertEquals(night.delivered(Consumer.Homes), 1_000)
    assertEquals(night.delivered(Consumer.Repairs), 2_000)
    assertEquals(night.remainingLitres, 0)
  }

  test("a litre that cannot be split stays in the reservoir") {
    val night = Distribution.distribute(
      1,
      List(
        AllocationProposal(Consumer.Homes, 2, Priority.Critical),
        AllocationProposal(Consumer.Repairs, 2, Priority.Critical)
      )
    )

    assertEquals(night.totalDelivered + night.remainingLitres, 1)
  }

  test("homes get a margin on cold nights") {
    val town = ChristmasTown(ForecastOptimizer())

    val night = town.night(
      WaterNetwork(20_000, List(Reading(Consumer.Homes, 1_000), Reading(Consumer.Repairs, 400)))
    )

    assertEquals(night.delivered(Consumer.Homes), 1_100)
    assertEquals(night.delivered(Consumer.Repairs), 400)
  }
