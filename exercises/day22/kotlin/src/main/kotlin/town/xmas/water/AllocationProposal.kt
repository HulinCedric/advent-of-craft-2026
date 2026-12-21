package town.xmas.water

data class AllocationProposal(
    val consumer: Consumer,
    val requestedLitres: Int,
    val priority: Priority,
)
