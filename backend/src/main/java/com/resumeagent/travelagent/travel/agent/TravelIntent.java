package com.resumeagent.travelagent.travel.agent;

import java.util.List;

public record TravelIntent(
        String destinationType,
        String pace,
        List<String> interestTags,
        List<String> constraints,
        String riskLevel
) {
}
