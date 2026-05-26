package com.resumeagent.travelagent.travel.model;

import java.math.BigDecimal;

public record MealSuggestion(
        String timeRange,
        String name,
        String type,
        String location,
        BigDecimal estimatedCost,
        String reason
) {
}
