package com.christmastown.creditbureau

import java.math.BigDecimal

data class CraftAllocationRequest(
    val elfName: String,
    val project: String,
    val requestedBudget: BigDecimal,
    val yearsOfService: Int,
    val deliveredProjectsLastYear: Int,
    val lateDeliveriesLastYear: Int,
)
