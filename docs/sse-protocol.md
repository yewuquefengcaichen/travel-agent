# SSE 协议

接口：

```text
POST /api/travel-plans/stream
Content-Type: application/json
Accept: text/event-stream
```

SSE 的 `data` 是 JSON，结构为：

```json
{
  "type": "LLM_DELTA",
  "recordId": 1,
  "delta": "Markdown 增量文本",
  "status": "GENERATING",
  "agentStep": null,
  "toolCall": null,
  "structuredResult": null,
  "error": null,
  "timestamp": "2026-05-24T10:00:00"
}
```

事件类型：

- `PLAN_STARTED`
- `REQUEST_VALIDATED`
- `AGENT_STEP_STARTED`
- `AGENT_STEP_COMPLETED`
- `AGENT_STEP_FAILED`
- `TOOL_CALL_STARTED`
- `TOOL_CALL_COMPLETED`
- `TOOL_CALL_FAILED`
- `LLM_DELTA`
- `MARKDOWN_COMPLETED`
- `STRUCTURED_RESULT_STARTED`
- `STRUCTURED_RESULT_COMPLETED`
- `PLAN_COMPLETED`
- `PLAN_FAILED`
- `PLAN_CANCELLED`

前端根据 `LLM_DELTA` 拼接 Markdown，根据 `AGENT_STEP_*` 更新 Agent Trace，根据 `TOOL_CALL_*` 更新工具卡，根据 `STRUCTURED_RESULT_COMPLETED` 渲染结构化行程。
