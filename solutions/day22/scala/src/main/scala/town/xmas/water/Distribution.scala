package town.xmas.water

import scala.collection.mutable
import scala.util.boundary
import scala.util.boundary.break

object Distribution:
  private val ServingOrder = List(Need.Essential, Need.Discretionary)

  def distribute(reservoirLitres: Int, proposals: List[AllocationProposal]): NightResult =
    val deliveries = mutable.Map.empty[Consumer, Int]
    var remaining = reservoirLitres

    boundary:
      for need <- ServingOrder do
        val tier = tierOf(need, proposals)
        val shortTier = demandOf(tier) > remaining
        val served = serve(tier, remaining)
        deliveries ++= served
        remaining -= served.values.sum
        if shortTier then break()

    NightResult(deliveries.toMap, remaining)

  private def tierOf(need: Need, proposals: List[AllocationProposal]): List[AllocationProposal] =
    proposals.filter(_.consumer.need == need)

  private def demandOf(tier: List[AllocationProposal]): Long =
    tier.map(_.requestedLitres.toLong).sum

  private def serve(tier: List[AllocationProposal], available: Int): Map[Consumer, Int] =
    val demand = demandOf(tier)
    tier.map { proposal =>
      val litres =
        if demand <= available then proposal.requestedLitres
        else shareRoundedDown(available, proposal.requestedLitres, demand)
      proposal.consumer -> litres
    }.toMap

  private def shareRoundedDown(available: Int, requested: Int, demand: Long): Int =
    (available.toLong * requested / demand).toInt
