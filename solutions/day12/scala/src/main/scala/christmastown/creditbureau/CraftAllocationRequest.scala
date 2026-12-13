package christmastown.creditbureau

case class CraftAllocationRequest(
    elfName: String,
    project: String,
    requestedBudget: BigDecimal,
    yearsOfService: Int,
    deliveredProjectsLastYear: Int,
    lateDeliveriesLastYear: Int
)
