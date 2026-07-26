# 行境 Atlas / Atlas Travel Agent

一个本地可运行的 AI 旅行规划 Agent 项目。它把旅行需求表单、后端 Agent 编排、工具调用、SSE 流式输出、结构化行程结果、历史记录和导出能力串成一条完整链路，适合作为 AI Agent 产品 Demo、作品集项目和开源学习样例。

当前版本：`v0.1.0`

## 特性

- 三主题前端工作台：Atlas 明亮、Voyage 暗黑、BEAST 作战。
- 真实旅行规划交互：左侧输入、中间 Day 时间线结果、右侧 Agent 辅助信息。
- 后端 Agent 工作流：参数校验、意图分析、天气、POI、交通、预算、RAG、Markdown 生成、结构化结果生成与校验。
- SSE 流式事件：前端实时展示 Agent Trace、工具调用状态、LLM 增量文本和结构化结果。
- 结构化行程画布：按 Day 分组，活动按时间线展示时间、地点、预算、标签和交通建议。
- 历史记录与详情恢复：H2 文件数据库持久化请求、结果、Trace、工具调用和状态。
- 导出能力：支持 Markdown 和结构化 JSON 导出。
- 默认 mock / demo 模式：无需真实模型 Key 即可本地运行核心流程。

## 技术栈

- 前端：Vue 3、Vite、lucide-vue-next
- 后端：Java 17、Spring Boot 3.5、Spring WebFlux、Spring AI、R2DBC、H2
- 通信：HTTP + JSON SSE
- 数据：H2 文件数据库，默认位于 `backend/data/`
- RAG：本地 Markdown 知识库关键词检索

## 项目截图

首页工作台：

![首页工作台](docs/images/travel-agent-home.png)

结构化行程结果：

![结构化行程结果](docs/images/travel-agent-result.png)

移动端适配：

![移动端适配](docs/images/travel-agent-mobile.png)

## 项目结构

```text
.
├─ backend/                  Spring Boot 后端
├─ frontend/                 Vue 3 前端
├─ docs/                     Agent、SSE、结构化输出、工具系统文档
├─ .github/workflows/        GitHub Actions 构建检查
├─ docker-compose.yml
├─ Dockerfile.backend
├─ Dockerfile.frontend
└─ README.md
```

## 本地运行

前置要求：

- Java 17
- Maven 3.9+
- Node.js 20+
- npm

后端：

```powershell
cd backend
mvn spring-boot:run
```

默认地址：

```text
http://localhost:39217
```

前端：

```powershell
cd frontend
npm install
npm run dev
```

默认地址：

```text
http://localhost:39218
```

前端默认请求：

```text
http://localhost:39217/api/travel-plans
```

如需修改后端 API 地址：

```powershell
$env:VITE_TRAVEL_PLANS_API="http://localhost:39217/api/travel-plans"
```

## 环境变量

项目默认使用 `demo-key` 和 mock 工具链路，不需要真实模型 Key。

```powershell
$env:TRAVEL_AI_BASE_URL="http://localhost:8100"
$env:TRAVEL_AI_API_KEY="demo-key"
$env:TRAVEL_AI_MODEL="gpt-5.4"
$env:TRAVEL_AI_MODE="auto"
$env:TRAVEL_TOOL_PROVIDER="mock"
```

接入真实 OpenAI 兼容服务时，请只在本机环境变量或未提交的 `.env` 中配置真实 Key，不要写入前端代码或提交到 Git。

## API 摘要

生成旅行计划：

```http
POST /api/travel-plans/stream
Content-Type: application/json
Accept: text/event-stream
```

请求示例：

```json
{
  "departureCity": "成都",
  "destination": "重庆",
  "days": 2,
  "budget": "1500 元以内",
  "companions": "朋友",
  "interests": "美食、城市漫步、拍照",
  "travelStyle": "轻松不赶路"
}
```

历史与导出：

```text
GET /api/travel-plans
GET /api/travel-plans/{id}
GET /api/travel-plans/{id}/export?format=markdown
GET /api/travel-plans/{id}/export?format=json
```

完整事件协议见 [docs/sse-protocol.md](docs/sse-protocol.md)。

## 构建与验证

后端测试：

```powershell
cd backend
mvn test
```

前端构建：

```powershell
cd frontend
npm run build
```

当前 `frontend/package.json` 仅提供 `dev`、`build`、`preview` 脚本，没有 lint、typecheck、test 脚本。

## Docker

```powershell
docker compose up --build
```

服务：

- 前端：`http://localhost:39218`
- 后端：`http://localhost:39217`

## 安全说明

- 不要提交 `.env`、真实 API Key、token、password、私钥或本地数据库。
- `.gitignore` 默认排除 `node_modules/`、`dist/`、`target/`、`logs/`、`output/`、`.playwright-cli/` 和 `backend/data/*`。
- 真实模型 Key 应只放在后端环境变量中，不能打包进浏览器。
- 前端不使用 `v-html` 渲染模型输出。
- 后端会对请求字段做 Bean Validation，并对错误信息做基础脱敏。

## 文档

- [Agent 工作流](docs/agent-workflow.md)
- [项目架构与请求链路](docs/project-architecture.md)
- [SSE 协议](docs/sse-protocol.md)
- [结构化输出](docs/structured-output.md)
- [工具系统](docs/tool-system.md)
- [项目演示流程](docs/demo-walkthrough.md)
- [简历完善执行清单](docs/resume-action-plan.md)
- [简历包装](docs/resume-packaging.md)
- [面试项目卡片](docs/interview-project-card.md)
- [v0.1.0 发布说明](docs/release-v0.1.0.md)

## 许可证

MIT，见 [LICENSE](LICENSE)。
