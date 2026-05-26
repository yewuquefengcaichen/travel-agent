package com.resumeagent.travelagent.travel.model;

import java.math.BigDecimal;
import java.util.List;

public record Activity(
        String timeRange,
        String name,
        String description,
        String location,
        String reason,
        BigDecimal estimatedCost,
        List<String> tags,
        int priority,
        String indoorAlternative,
        boolean weatherSensitive
) {
}
