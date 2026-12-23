package town.xmas.water

final class ChristmasTown(optimizer: Optimizer):
  def night(network: WaterNetwork): NightResult =
    val proposals = optimizer.recommend(network)
    Distribution.distribute(network.reservoirLitres, proposals)
