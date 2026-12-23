package town.xmas.water

fun interface Optimizer {
    fun recommend(network: WaterNetwork): List<AllocationProposal>
}
