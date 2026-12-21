package town.xmas.water

import scala.collection.mutable

object Distribution:
  def distribute(reservoirLitres: Int, proposals: List[AllocationProposal]): NightResult =
    val tiers = proposals
      .sortBy(_.priority.ordinal)
      .groupBy(_.priority)
      .toList
      .sortBy((priority, _) => priority.ordinal)
      .map((_, tier) => tier)

    val deliveries = mutable.Map.empty[Consumer, Int]
    var remaining = reservoirLitres

    for tier <- tiers do
      val tierDemand = tier.map(_.requestedLitres).sum
      if tierDemand <= remaining then
        tier.foreach(proposal => deliveries(proposal.consumer) = proposal.requestedLitres)
        remaining -= tierDemand
      else
        // Not enough for this tier: share what is left fairly, in proportion to each request.
        for proposal <- tier do
          val share = math.round(remaining.toDouble * proposal.requestedLitres / tierDemand).toInt
          deliveries(proposal.consumer) = share
        remaining = 0

    NightResult(deliveries.toMap, remaining)
