package com.resumeagent.travelagent.travel.model;

import java.math.BigDecimal;

public record BudgetBreakdown(
        String currency,
        BigDecimal totalEstimated,
        BigDecimal accommodation,
        BigDecimal food,
        BigDecimal transport,
        BigDecimal tickets,
        BigDecimal shopping,
        BigDecimal buffer,
        String note
) {
}
