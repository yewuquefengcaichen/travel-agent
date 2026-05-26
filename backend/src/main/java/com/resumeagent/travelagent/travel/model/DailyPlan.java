package com.resumeagent.travelagent.travel.model;

import java.math.BigDecimal;
import java.util.List;

public record DailyPlan(
        int dayNumber,
        String dateLabel,
        String title,
        String theme,
        List<Activity> morningActivities,
        List<Activity> afternoonActivities,
        List<Activity> eveningActivities,
        List<MealSuggestion> meals,
        List<String> transportTips,
        BigDecimal estimatedCost,
        List<String> notes
) {
}
