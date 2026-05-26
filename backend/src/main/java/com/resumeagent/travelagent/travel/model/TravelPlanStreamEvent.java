package com.resumeagent.travelagent.travel.model;

import java.time.LocalDateTime;

public record TravelPlanStreamEvent(
        String type,
        Long recordId,
        String delta,
        String status,
        AgentStepRecord agentStep,
        ToolCallRecord toolCall,
        TravelPlanStructuredResult structuredResult,
        String error,
        LocalDateTime timestamp
) {

    public static TravelPlanStreamEvent of(
            String type,
            Long recordId,
            String delta,
            String status,
            AgentStepRecord agentStep,
            ToolCallRecord toolCall,
            TravelPlanStructuredResult structuredResult,
            String error
    ) {
        return new TravelPlanStreamEvent(
                type,
                recordId,
                delta,
                status,
                agentStep,
                toolCall,
                structuredResult,
                error,
                LocalDateTime.now()
        );
    }
}
