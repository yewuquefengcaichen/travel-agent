package com.resumeagent.travelagent.travel.tools;

public record BudgetEstimateToolInput(
        String destination,
        int days,
        String budgetText,
        String companions,
        String travelStyle
) {
}
