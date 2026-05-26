# 结构化输出

结构化结果类型是 `TravelPlanStructuredResult`，核心字段包括：

- `title`
- `summary`
- `departureCity`
- `destination`
- `days`
- `highlights`
- `dailyPlans`
- `budgetBreakdown`
- `weatherSummary`
- `transportSummary`
- `poiSummary`
- `riskWarnings`
- `packingTips`
- `localTips`
- `assumptions`

后端使用 `TravelPlanStructuredResultValidator` 校验：

- `dailyPlans.size == days`
- 每天必须有上午、下午、晚上活动
- 必须有预算总估算
- 必须有标题和目的地

如果未来接真实模型 JSON 输出，可以在 Markdown 完成后增加一次 strict JSON prompt，再复用同一个 validator。
