package town.xmas.water

trait Optimizer:
  def recommend(network: WaterNetwork): List[AllocationProposal]
