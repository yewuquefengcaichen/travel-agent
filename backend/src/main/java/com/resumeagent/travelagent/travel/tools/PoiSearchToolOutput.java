package com.resumeagent.travelagent.travel.tools;

import java.util.List;

public record PoiSearchToolOutput(
        List<PoiCandidate> poiCandidates,
        List<String> categories,
        List<String> warnings
) {
}
