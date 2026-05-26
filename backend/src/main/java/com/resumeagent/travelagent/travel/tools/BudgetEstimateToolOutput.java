package com.resumeagent.travelagent.travel.tools;

import java.util.List;

import com.resumeagent.travelagent.travel.model.BudgetBreakdown;

public record BudgetEstimateToolOutput(
        String currency,
        int totalEstimated,
        BudgetBreakdown breakdown,
        List<String> warnings
) {
}
