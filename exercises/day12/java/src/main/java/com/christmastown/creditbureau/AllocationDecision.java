package com.christmastown.creditbureau;

import java.math.BigDecimal;

public record AllocationDecision(AllocationResult result, BigDecimal approvedBudget) {}
