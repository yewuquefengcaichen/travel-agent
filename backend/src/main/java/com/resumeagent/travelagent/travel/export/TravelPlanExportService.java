package com.resumeagent.travelagent.travel.export;

import java.util.List;
import java.util.stream.Collectors;

import com.resumeagent.travelagent.travel.TravelPlanRecordDetail;
import com.resumeagent.travelagent.travel.model.AgentStepRecord;
import com.resumeagent.travelagent.travel.model.DailyPlan;
import com.resumeagent.travelagent.travel.model.ToolCallRecord;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TravelPlanExportService {

    public String toMarkdown(TravelPlanRecordDetail detail) {
        StringBuilder markdown = new StringBuilder();
        TravelPlanStructuredResult structured = detail.structuredResult();

        markdown.append("# ").append(title(detail, structured)).append("\n\n");
        markdown.append("## 基本信息\n\n");
        appendLine(markdown, "记录 ID", detail.id());
        appendLine(markdown, "状态", detail.status());
        appendLine(markdown, "出发地", detail.departureCity());
        appendLine(markdown, "目的地", detail.destination());
        appendLine(markdown, "天数", detail.days());
        appendLine(markdown, "预算", detail.budget());
        appendLine(markdown, "同行人", detail.companions());
        appendLine(markdown, "兴趣", detail.interests());
        appendLine(markdown, "旅行风格", detail.travelStyle());
        appendLine(markdown, "创建时间", detail.createdAt());
        appendLine(markdown, "完成时间", detail.completedAt());
        if (StringUtils.hasText(detail.errorMessage())) {
            appendLine(markdown, "错误信息", detail.errorMessage());
        }
        markdown.append("\n");

        if (structured != null) {
            appendStructuredResult(markdown, structured);
        } else if (StringUtils.hasText(detail.content())) {
            markdown.append("## 旅行计划\n\n").append(detail.content()).append("\n");
        } else {
            markdown.append("## 旅行计划\n\n暂无可导出的行程内容。\n\n");
        }

        appendTraceSummary(markdown, detail.agentTrace());
        appendToolSummary(markdown, detail.toolCalls());
        return markdown.toString();
    }

    private void appendStructuredResult(StringBuilder markdown, TravelPlanStructuredResult structured) {
        markdown.append("## 摘要\n\n");
        markdown.append(nullToEmpty(structured.summary())).append("\n\n");

        if (structured.highlights() != null && !structured.highlights().isEmpty()) {
            markdown.append("## 推荐亮点\n\n");
            appendBullets(markdown, structured.highlights());
            markdown.append("\n");
        }

        markdown.append("## 每日行程\n\n");
        for (DailyPlan day : structured.dailyPlans()) {
            markdown.append("### Day ").append(day.dayNumber()).append(" - ").append(nullToEmpty(day.title())).append("\n\n");
            appendBullets(markdown, List.of(
                    "主题：" + nullToEmpty(day.theme()),
                    "上午：" + activityNames(day.morningActivities()),
                    "下午：" + activityNames(day.afternoonActivities()),
                    "晚上：" + activityNames(day.eveningActivities()),
                    "餐饮：" + (day.meals() == null ? "" : day.meals().stream().map(meal -> meal.name()).collect(Collectors.joining(" / "))),
                    "交通：" + (day.transportTips() == null ? "" : String.join(" / ", day.transportTips())),
                    "预估花费：" + day.estimatedCost()
            ));
            markdown.append("\n");
        }

        markdown.append("## 天气建议\n\n").append(nullToEmpty(structured.weatherSummary())).append("\n\n");
        markdown.append("## 交通建议\n\n").append(nullToEmpty(structured.transportSummary())).append("\n\n");
        markdown.append("## 预算拆分\n\n");
        if (structured.budgetBreakdown() != null) {
            appendLine(markdown, "币种", structured.budgetBreakdown().currency());
            appendLine(markdown, "总估算", structured.budgetBreakdown().totalEstimated());
            appendLine(markdown, "住宿", structured.budgetBreakdown().accommodation());
            appendLine(markdown, "餐饮", structured.budgetBreakdown().food());
            appendLine(markdown, "交通", structured.budgetBreakdown().transport());
            appendLine(markdown, "门票", structured.budgetBreakdown().tickets());
            appendLine(markdown, "购物", structured.budgetBreakdown().shopping());
            appendLine(markdown, "机动", structured.budgetBreakdown().buffer());
            appendLine(markdown, "说明", structured.budgetBreakdown().note());
        }
        markdown.append("\n");

        markdown.append("## POI 摘要\n\n").append(nullToEmpty(structured.poiSummary())).append("\n\n");
        markdown.append("## 风险提醒\n\n");
        appendBullets(markdown, structured.riskWarnings());
        markdown.append("\n");
        markdown.append("## 本地建议\n\n");
        appendBullets(markdown, structured.localTips());
        markdown.append("\n");
        markdown.append("## 假设和限制\n\n");
        appendBullets(markdown, structured.assumptions());
        markdown.append("\n");
    }

    private void appendTraceSummary(StringBuilder markdown, List<AgentStepRecord> trace) {
        markdown.append("## Agent Trace 摘要\n\n");
        if (trace == null || trace.isEmpty()) {
            markdown.append("- 无 Agent Trace 记录\n\n");
            return;
        }
        for (AgentStepRecord step : trace) {
            markdown.append("- [").append(step.status()).append("] ")
                    .append(step.title()).append("：")
                    .append(nullToEmpty(step.message())).append("\n");
        }
        markdown.append("\n");
    }

    private void appendToolSummary(StringBuilder markdown, List<ToolCallRecord> toolCalls) {
        markdown.append("## 工具调用摘要\n\n");
        if (toolCalls == null || toolCalls.isEmpty()) {
            markdown.append("- 无工具调用记录\n\n");
            return;
        }
        for (ToolCallRecord tool : toolCalls) {
            markdown.append("- [").append(tool.status()).append("] ")
                    .append(tool.toolName()).append("，耗时 ")
                    .append(tool.durationMs()).append(" ms");
            if (StringUtils.hasText(tool.errorMessage())) {
                markdown.append("，错误：").append(tool.errorMessage());
            }
            markdown.append("\n");
        }
        markdown.append("\n");
    }

    private String title(TravelPlanRecordDetail detail, TravelPlanStructuredResult structured) {
        if (structured != null && StringUtils.hasText(structured.title())) {
            return structured.title();
        }
        return detail.destination() + " " + detail.days() + " 日旅行计划";
    }

    private String activityNames(List<com.resumeagent.travelagent.travel.model.Activity> activities) {
        if (activities == null || activities.isEmpty()) {
            return "未安排";
        }
        return activities.stream().map(activity -> activity.name()).collect(Collectors.joining(" / "));
    }

    private void appendBullets(StringBuilder markdown, List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            markdown.append("- 无\n");
            return;
        }
        lines.forEach(line -> markdown.append("- ").append(line).append("\n"));
    }

    private void appendLine(StringBuilder markdown, String label, Object value) {
        markdown.append("- ").append(label).append("：").append(value == null ? "" : value).append("\n");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
