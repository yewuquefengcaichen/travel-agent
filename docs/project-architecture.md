# 项目架构与请求链路

本文用于作品集展示和面试讲解，说明 AI 旅行规划智能体系统的整体架构、核心链路和可扩展点。

## 一句话架构

前端通过 SSE 接收旅行计划生成过程，后端把一次 AI 生成抽象为可持久化任务，并通过 Agent 编排串联需求理解、工具调用、RAG 检索、模型生成、结构化结果校验、历史记录和导出能力。

## 架构图

```text
┌──────────────────────── Frontend: Vue 3 工作台 ────────────────────────┐
│  需求表单  │  SSE 流式结果  │  Agent Trace  │  Tool Console  │ 历史记录 │
└────────────┬───────────────────────────────────────────────────────────┘
             │ POST /api/travel-plans/stream
             │ Accept: text/event-stream
             ▼
┌──────────────────── Backend: Spring Boot WebFlux ──────────────────────┐
│ TravelPlanController                                                    │
│   └─ TravelPlanService                                                  │
│       └─ TravelPlanAgentOrchestrator                                    │
│           ├─ 参数校验 / 意图分析                                        │
│           ├─ WeatherTool / PoiSearchTool / TransportTool / BudgetTool   │
│           ├─ TravelKnowledgeService 本地 Markdown RAG 检索              │
│           ├─ Spring AI / OpenAI 兼容模型流式生成 Markdown                │
│           ├─ TravelPlanStructuredResultFactory                          │
│           └─ TravelPlanStructuredResultValidator                        │
└────────────┬───────────────────────────────────────────────────────────┘
             │ 保存任务、结果、Trace、工具调用和错误信息
             ▼
┌──────────────────────── Data / Export ─────────────────────────────────┐
│ R2DBC + H2: travel_plan_record                                          │
│ Markdown 导出 / JSON 导出 / 历史列表 / 历史详情恢复                     │
└────────────────────────────────────────────────────────────────────────┘
```

## 核心请求链路

1. 用户在前端填写出发地、目的地、天数、预算、同行人、兴趣偏好和旅行风格。
2. 前端调用 `POST /api/travel-plans/stream`，使用 `Accept: text/event-stream` 接收流式事件。
3. 后端创建 `travel_plan_record`，初始状态为 `GENERATING`。
4. 后端执行参数校验、意图分析，并推送 `REQUEST_VALIDATED`、`AGENT_STEP_STARTED` 等事件。
5. Agent 编排器调用天气、POI、交通、预算工具，并记录每次工具调用的输入、输出和状态。
6. 后端检索本地 `travel-knowledge` Markdown 知识库，把 RAG 片段和工具结果合并进 Prompt。
7. 模型以流式方式生成 Markdown，后端持续推送 `LLM_DELTA`，前端实时拼接展示。
8. Markdown 完成后，后端生成结构化行程结果并校验 Day 数、活动、预算、标题、目的地等必要字段。
9. 后端保存 Markdown、结构化 JSON、Agent Trace、工具调用记录，并推送 `STRUCTURED_RESULT_COMPLETED` 和 `PLAN_COMPLETED`。
10. 用户后续可从历史记录恢复表单、结果、Trace 和工具调用，也可以导出 Markdown / JSON。

## 为什么这样设计

- SSE 适合服务端单向推送长文本生成过程，比普通 HTTP 更早给用户反馈，比 WebSocket 更轻量。
- 任务持久化让 AI 生成从一次性响应变成可追踪业务数据，支持历史、失败排查、取消、导出和后续重新生成。
- 工具接口把天气、POI、交通、预算和 RAG 拆开，后续可以把 mock provider 替换成真实 API。
- 结构化结果让前端不依赖 Markdown 解析业务含义，可以稳定渲染 Day 行程、预算、餐食、风险提示和路线预览。
- 本地 mock / demo 模式降低运行门槛，适合作品集、教学和面试演示。

## 关键代码位置

| 能力 | 文件 |
| --- | --- |
| SSE 接口 | `backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanController.java` |
| 生成服务 | `backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanService.java` |
| Agent 编排 | `backend/src/main/java/com/resumeagent/travelagent/travel/agent/TravelPlanAgentOrchestrator.java` |
| Prompt 构造 | `backend/src/main/java/com/resumeagent/travelagent/travel/TravelPromptFactory.java` |
| 结构化结果 | `backend/src/main/java/com/resumeagent/travelagent/travel/model/TravelPlanStructuredResult.java` |
| 结构化校验 | `backend/src/main/java/com/resumeagent/travelagent/travel/agent/TravelPlanStructuredResultValidator.java` |
| 历史记录 | `backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanRecordRepository.java` |
| 导出能力 | `backend/src/main/java/com/resumeagent/travelagent/travel/export/TravelPlanExportService.java` |
| 前端工作台 | `frontend/src/App.vue` |
| 前端样式 | `frontend/src/styles.css` |

## 可扩展方向

1. 接入真实天气、地图、POI 或交通 API，保留 mock provider 作为本地演示和测试降级。
2. 增加 PDF 导出，把结构化行程渲染成可分享文件。
3. 增加收藏、版本对比和重新生成，让历史记录从查询能力升级为用户资产。
4. 引入用户偏好画像，用历史行程和显式偏好增强 RAG 检索。
5. 增加更严格的模型 JSON 输出链路，提高结构化结果稳定性。

