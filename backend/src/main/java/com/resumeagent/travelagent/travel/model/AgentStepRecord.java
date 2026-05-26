package com.resumeagent.travelagent.travel.model;

import java.time.LocalDateTime;

public record AgentStepRecord(
        String stepKey,
        String title,
        String status,
        String message,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        String payloadJson
) {

    public static AgentStepRecord started(String stepKey, String title, String message, String payloadJson) {
        return new AgentStepRecord(stepKey, title, "RUNNING", message, LocalDateTime.now(), null, payloadJson);
    }

    public AgentStepRecord completed(String message, String payloadJson) {
        return new AgentStepRecord(stepKey, title, "COMPLETED", message, startedAt, LocalDateTime.now(), payloadJson);
    }

    public AgentStepRecord failed(String message, String payloadJson) {
        return new AgentStepRecord(stepKey, title, "FAILED", message, startedAt, LocalDateTime.now(), payloadJson);
    }
}
