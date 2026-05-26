package com.resumeagent.travelagent.travel;

import java.time.Duration;
import java.util.Collections;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.resumeagent.travelagent.travel.model.AgentStepRecord;
import com.resumeagent.travelagent.travel.model.ToolCallRecord;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;

public record TravelPlanRecordDetail(
        Long id,
        String departureCity,
        String destination,
        int days,
        String budget,
        String companions,
        String interests,
        String travelStyle,
        String status,
        String content,
        String errorMessage,
        TravelPlanStructuredResult structuredResult,
        List<AgentStepRecord> agentTrace,
        List<ToolCallRecord> toolCalls,
        String requestJson,
        String structuredResultJson,
        String agentTraceJson,
        String toolCallsJson,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime completedAt,
        Long durationMs,
        String error
) {

    public static TravelPlanRecordDetail from(TravelPlanRecord record, TravelJsonCodec jsonCodec) {
        return new TravelPlanRecordDetail(
                record.getId(),
                record.getDepartureCity(),
                record.getDestination(),
                record.getDays(),
                record.getBudget(),
                record.getCompanions(),
                record.getInterests(),
                record.getTravelStyle(),
                record.getStatus(),
                record.getContent(),
                record.getErrorMessage(),
                parseStructuredResult(record.getStructuredResultJson(), jsonCodec),
                parseAgentTrace(record.getAgentTraceJson(), jsonCodec),
                parseToolCalls(record.getToolCallsJson(), jsonCodec),
                record.getRequestJson(),
                record.getStructuredResultJson(),
                record.getAgentTraceJson(),
                record.getToolCallsJson(),
                record.getCreatedAt(),
                record.getUpdatedAt(),
                record.getCompletedAt(),
                durationMs(record),
                record.getErrorMessage()
        );
    }

    private static TravelPlanStructuredResult parseStructuredResult(String json, TravelJsonCodec jsonCodec) {
        return jsonCodec.fromJson(json, TravelPlanStructuredResult.class);
    }

    private static List<AgentStepRecord> parseAgentTrace(String json, TravelJsonCodec jsonCodec) {
        List<AgentStepRecord> records = jsonCodec.fromJson(json, new TypeReference<List<AgentStepRecord>>() {
        });
        return records == null ? Collections.emptyList() : records;
    }

    private static List<ToolCallRecord> parseToolCalls(String json, TravelJsonCodec jsonCodec) {
        List<ToolCallRecord> records = jsonCodec.fromJson(json, new TypeReference<List<ToolCallRecord>>() {
        });
        return records == null ? Collections.emptyList() : records;
    }

    private static Long durationMs(TravelPlanRecord record) {
        LocalDateTime end = record.getCompletedAt() == null ? record.getUpdatedAt() : record.getCompletedAt();
        if (record.getCreatedAt() == null || end == null) {
            return null;
        }
        return Duration.between(record.getCreatedAt(), end).toMillis();
    }
}
