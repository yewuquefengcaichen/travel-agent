package com.resumeagent.travelagent.travel.agent;

import com.resumeagent.travelagent.travel.model.DailyPlan;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class TravelPlanStructuredResultValidator {

    public void validate(TravelPlanStructuredResult result) {
        if (result == null) {
            throw new IllegalArgumentException("结构化结果为空");
        }
        if (!StringUtils.hasText(result.title()) || !StringUtils.hasText(result.destination())) {
            throw new IllegalArgumentException("结构化结果缺少标题或目的地");
        }
        if (result.days() < 1 || result.dailyPlans() == null || result.dailyPlans().size() != result.days()) {
            throw new IllegalArgumentException("结构化日程数量与旅行天数不一致");
        }
        if (result.budgetBreakdown() == null || result.budgetBreakdown().totalEstimated() == null) {
            throw new IllegalArgumentException("结构化结果缺少预算拆分");
        }
        for (DailyPlan day : result.dailyPlans()) {
            if (day.morningActivities() == null || day.morningActivities().isEmpty()
                    || day.afternoonActivities() == null || day.afternoonActivities().isEmpty()
                    || day.eveningActivities() == null || day.eveningActivities().isEmpty()) {
                throw new IllegalArgumentException("每天必须包含上午、下午、晚上活动");
            }
        }
    }
}
