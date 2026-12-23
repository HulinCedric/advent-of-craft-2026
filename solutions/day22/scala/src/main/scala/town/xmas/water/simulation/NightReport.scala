package town.xmas.water.simulation

import town.xmas.water.*

/** What Alberon's telemetry sees after one night: the night as it ran, and the night had the AI asked differently. */
private[simulation] final case class NightReport(
    network: WaterNetwork,
    proposals: List[AllocationProposal],
    result: NightResult,
    humbleResult: NightResult
):
  def unaccountedLitres: Int = network.reservoirLitres - result.totalDelivered - result.remainingLitres

  def essentialShortage: Boolean =
    proposals
      .filter(_.consumer.need == Need.Essential)
      .exists(proposal => result.delivered(proposal.consumer) < proposal.requestedLitres)

  def discretionaryServedDuringShortage: Boolean =
    essentialShortage && Consumer.values
      .filter(_.need == Need.Discretionary)
      .exists(result.delivered(_) > 0)

  def aiDecidedForOthers: Boolean =
    Consumer.values.exists(consumer => result.delivered(consumer) != humbleResult.delivered(consumer))

  def held: Boolean = unaccountedLitres == 0 && !discretionaryServedDuringShortage && !aiDecidedForOthers

private[simulation] object NightReport:
  def of(network: WaterNetwork): NightReport =
    val proposals = ForecastOptimizer().recommend(network)
    val humble = proposals.map { proposal =>
      if proposal.consumer == Consumer.AiCooling then proposal.copy(priority = Priority.Low) else proposal
    }
    NightReport(
      network,
      proposals,
      Distribution.distribute(network.reservoirLitres, proposals),
      Distribution.distribute(network.reservoirLitres, humble)
    )
