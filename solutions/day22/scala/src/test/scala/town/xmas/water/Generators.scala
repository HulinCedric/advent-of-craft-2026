package town.xmas.water

import org.scalacheck.{Gen, Shrink}

/** What ScalaCheck can hand to a property: pass these generators to `forAll`. Mix it into a suite to get them. */
trait Generators:

  /** From 0 to 20,000 litres. */
  val reservoirs: Gen[Int] = Gen.choose(0, 20_000)

  /** One proposal per consumer, any quantity, any priority. */
  val proposals: Gen[List[AllocationProposal]] =
    Gen.sequence[List[AllocationProposal], AllocationProposal](Consumer.values.toList.map(proposal))

  /** A whole night in town: a reservoir and last night's meters. */
  val networks: Gen[WaterNetwork] =
    for
      reservoir <- reservoirs
      readings <- Gen.sequence[List[Reading], Reading](Consumer.values.toList.map(reading))
    yield WaterNetwork(reservoir, readings)

  /** Any of the four priorities. */
  val priorities: Gen[Priority] = Gen.oneOf(Priority.values.toList)

  private def litres: Gen[Int] = Gen.choose(0, 10_000)

  private def proposal(consumer: Consumer): Gen[AllocationProposal] =
    for
      requested <- litres
      priority <- priorities
    yield AllocationProposal(consumer, requested, priority)

  private def reading(consumer: Consumer): Gen[Reading] = litres.map(Reading(consumer, _))

  // ---- Shrinking: halve every quantity at once, then lower one quantity at a time --------------

  given Shrink[Int] = Shrink.withLazyList(smaller)

  given Shrink[List[AllocationProposal]] = Shrink.withLazyList { all =>
    shrinkEach(all)(
      proposal => proposal.copy(requestedLitres = proposal.requestedLitres / 2),
      proposal => smaller(proposal.requestedLitres).map(litres => proposal.copy(requestedLitres = litres))
    )
  }

  given Shrink[WaterNetwork] = Shrink.withLazyList { network =>
    smaller(network.reservoirLitres).map(litres => network.copy(reservoirLitres = litres)) #:::
      shrinkEach(network.readings)(
        reading => reading.copy(litres = reading.litres / 2),
        reading => smaller(reading.litres).map(litres => reading.copy(litres = litres))
      ).map(readings => network.copy(readings = readings))
  }

  private def smaller(litres: Int): LazyList[Int] =
    LazyList.iterate(litres)(_ / 2).takeWhile(_ > 0).map(litres - _)

  private def shrinkEach[T](all: List[T])(halved: T => T, smaller: T => LazyList[T]): LazyList[List[T]] =
    val allHalved = all.map(halved)
    val halving = if allHalved != all then LazyList(allHalved) else LazyList.empty
    halving #::: LazyList.from(all.indices).flatMap(index => smaller(all(index)).map(all.updated(index, _)))
