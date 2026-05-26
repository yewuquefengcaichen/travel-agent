package com.resumeagent.travelagent.travel.tools;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.resumeagent.travelagent.travel.model.BudgetBreakdown;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "travel.tools", name = "provider", havingValue = "mock", matchIfMissing = true)
public class MockBudgetEstimateTool implements TravelTool<BudgetEstimateToolInput, BudgetEstimateToolOutput> {

    @Override
    public String getName() {
        return "MockBudgetEstimateTool";
    }

    @Override
    public String getDescription() {
        return "按天数、风格和预算文本估算费用";
    }

    @Override
    public BudgetEstimateToolOutput execute(BudgetEstimateToolInput input) {
        int base = input.travelStyle().contains("高性价比") ? 360 : 520;
        if (input.travelStyle().contains("特种兵")) {
            base = 420;
        }
        if (input.destination().contains("川西")) {
            base += 220;
        }
        int total = Math.max(300, base * input.days());
        BigDecimal accommodation = BigDecimal.valueOf(total * 0.32);
        BigDecimal food = BigDecimal.valueOf(total * 0.24);
        BigDecimal transport = BigDecimal.valueOf(total * 0.24);
        BigDecimal tickets = BigDecimal.valueOf(total * 0.10);
        BigDecimal shopping = BigDecimal.valueOf(total * 0.04);
        BigDecimal buffer = BigDecimal.valueOf(total * 0.06);
        List<String> warnings = new ArrayList<>();
        int budgetLimit = parseBudgetLimit(input.budgetText());
        if (budgetLimit > 0 && total > budgetLimit) {
            warnings.add("估算费用可能超过预算，建议减少跨城交通或住宿标准");
        }
        if (warnings.isEmpty()) {
            warnings.add("预算整体可控，建议保留 5%-10% 机动金");
        }
        BudgetBreakdown breakdown = new BudgetBreakdown("CNY", BigDecimal.valueOf(total), accommodation, food, transport, tickets, shopping, buffer, "Mock 估算，可替换为规则引擎或真实价格 API");
        return new BudgetEstimateToolOutput("CNY", total, breakdown, warnings);
    }

    private int parseBudgetLimit(String budgetText) {
        String digits = budgetText == null ? "" : budgetText.replaceAll("[^0-9]", "");
        if (digits.isBlank()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }
}
