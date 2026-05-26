package com.resumeagent.travelagent.travel.tools;

import java.util.List;

public record PoiCandidate(
        String name,
        String category,
        String address,
        double score,
        String reason,
        List<String> tags
) {
}
