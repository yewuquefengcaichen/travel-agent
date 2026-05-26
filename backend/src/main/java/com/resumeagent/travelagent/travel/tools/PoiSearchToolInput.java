package com.resumeagent.travelagent.travel.tools;

public record PoiSearchToolInput(
        String destination,
        String interests,
        int days,
        String companions
) {
}
