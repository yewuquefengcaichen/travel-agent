package com.resumeagent.travelagent.travel.model;

import java.time.LocalDateTime;
import java.util.List;

public record TravelPlanStructuredResult(
        String title,
        String summary,
        String departureCity,
        String destination,
        int days,
        String budgetText,
        String companions,
        String interests,
        String travelStyle,
        List<String> highlights,
        List<DailyPlan> dailyPlans,
        BudgetBreakdown budgetBreakdown,
        String weatherSummary,
        String transportSummary,
        String poiSummary,
        List<String> riskWarnings,
        List<String> packingTips,
        List<String> localTips,
        List<String> assumptions,
        LocalDateTime generatedAt
) {
}
