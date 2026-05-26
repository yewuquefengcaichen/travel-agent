package com.resumeagent.travelagent.travel;

import java.time.LocalDateTime;

public record TravelPlanRecordSummary(
        Long id,
        String departureCity,
        String destination,
        int days,
        String budget,
        String companions,
        String interests,
        String travelStyle,
        String status,
        String contentPreview,
        String errorMessage,
        boolean hasStructuredResult,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static TravelPlanRecordSummary from(TravelPlanRecord record) {
        return new TravelPlanRecordSummary(
                record.getId(),
                record.getDepartureCity(),
                record.getDestination(),
                record.getDays(),
                record.getBudget(),
                record.getCompanions(),
                record.getInterests(),
                record.getTravelStyle(),
                record.getStatus(),
                preview(record.getContent()),
                record.getErrorMessage(),
                record.getStructuredResultJson() != null && !record.getStructuredResultJson().isBlank(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }

    private static String preview(String content) {
        if (content == null || content.isBlank()) {
            return "";
        }

        String normalized = content.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= 90) {
            return normalized;
        }
        return normalized.substring(0, 90) + "...";
    }
}
