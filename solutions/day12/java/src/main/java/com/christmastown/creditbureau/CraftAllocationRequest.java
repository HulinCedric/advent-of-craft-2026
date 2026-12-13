package com.christmastown.creditbureau;

import java.math.BigDecimal;

public record CraftAllocationRequest(
    String elfName,
    String project,
    BigDecimal requestedBudget,
    int yearsOfService,
    int deliveredProjectsLastYear,
    int lateDeliveriesLastYear
) {}
