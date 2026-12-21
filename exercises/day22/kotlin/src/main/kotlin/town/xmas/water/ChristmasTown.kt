package town.xmas.water

class ChristmasTown(private val optimizer: Optimizer) {

    fun night(network: WaterNetwork): NightResult {
        val proposals = optimizer.recommend(network)
        return Distribution.distribute(network.reservoirLitres, proposals)
    }
}
