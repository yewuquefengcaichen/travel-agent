package com.resumeagent.travelagent.travel.tools;

import java.util.List;

public record TransportAdviceToolOutput(
        String arrivalAdvice,
        List<String> localTransport,
        List<String> routeTips,
        List<String> warnings
) {
}
