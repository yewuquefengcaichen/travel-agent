# Agent 工作流

当前后端不再只把用户输入拼成 Prompt，而是通过 `TravelPlanAgentOrchestrator` 执行真实工作流：

1. 创建 `travel_plan_record`，状态为 `GENERATING`。
2. 参数校验和用户意图分析。
3. 调用天气、POI、交通、预算 mock 工具。
4. 检索本地 `travel-knowledge` Markdown 知识库。
5. 合并用户需求、工具结果和 RAG 片段构造 Prompt。
6. 流式生成 Markdown。
7. 生成并校验 `TravelPlanStructuredResult`。
8. 保存 Markdown、结构化 JSON、Agent Trace、工具调用记录。
9. 推送 `PLAN_COMPLETED`、`PLAN_FAILED` 或保存 `CANCELLED`。

mock 工具是可替换点。未来接真实天气、地图和 POI API 时，只需要新增 `TravelTool<I, O>` 实现，并通过配置切换 provider。
