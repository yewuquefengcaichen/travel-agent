package com.resumeagent.travelagent.travel.model;

import java.time.LocalDateTime;

public record ToolCallRecord(
        String toolName,
        String status,
        String inputJson,
        String outputJson,
        String errorMessage,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        long durationMs
) {
}
