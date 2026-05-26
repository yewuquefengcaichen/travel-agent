# v0.1.0 发布说明

`v0.1.0` 是行境 Atlas / Atlas Travel Agent 的公开展示 baseline。

## 版本定位

这个版本固定当前核心产品形态：

- 三主题旅行规划 Web App。
- 后端 Agent 编排与 SSE 流式输出。
- 工具调用、RAG、结构化结果、历史记录和导出闭环。
- 默认 mock / demo 模式，方便无真实模型 Key 的情况下本地体验。

## 前端范围

- 保留 Atlas 明亮、Voyage 暗黑、BEAST 作战三套主题。
- 保留左输入、中行程、右辅助布局。
- 中间行程结果区优先展示真实后端结构化结果。
- Agent Trace、Tool Console、Copilot 作为辅助信息弱化展示。

## 后端范围

- `POST /api/travel-plans/stream` SSE 生成接口。
- `GET /api/travel-plans` 历史列表。
- `GET /api/travel-plans/{id}` 历史详情。
- `GET /api/travel-plans/{id}/export` 导出 Markdown / JSON。
- H2 文件数据库持久化。

## 安全边界

- 仓库不包含真实 API Key。
- 真实 Key 只能通过后端环境变量注入。
- 本地数据库、日志、构建产物、调试截图不进入 Git。

## 验证命令

```powershell
cd backend
mvn test
```

```powershell
cd frontend
npm run build
```
