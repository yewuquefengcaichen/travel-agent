# 项目演示流程

这份文档用于面试或作品集展示时快速演示项目。建议控制在 3 到 6 分钟，先展示结果，再解释架构。

## 演示前准备

确认本机环境：

```powershell
java -version
mvn -version
node -v
npm -v
```

启动后端：

```powershell
cd backend
mvn spring-boot:run
```

启动前端：

```powershell
cd frontend
npm install
npm run dev
```

浏览器打开：

```text
http://localhost:39218
```

默认后端地址：

```text
http://localhost:39217/api/travel-plans
```

## 3 分钟演示顺序

1. 打开首页工作台，先说明这是一个 AI 旅行规划 Agent，不是普通 Prompt 页面。
2. 展示左侧输入区：出发地、目的地、天数、预算、同行人、兴趣偏好和旅行风格。
3. 点击“生成旅行规划”，说明前端通过 SSE 接收后端事件。
4. 观察状态变化：Agent Trace、工具调用状态、Markdown 增量输出和最终结构化结果。
5. 展示结构化 Day 行程：每天的上午、下午、晚上活动、预算、地点、标签、交通建议和路线预览。
6. 展示历史记录或导出按钮，说明后端会持久化生成任务，支持 Markdown / JSON 导出。
7. 切到 README 或架构文档，说明后端如何用 Agent 编排串联工具、RAG、模型生成和结构化校验。

## 讲解重点

可以按这条逻辑讲：

```text
这个项目把一次旅行计划生成抽象为一个任务。任务开始后，后端会创建记录，然后执行参数校验、意图分析、工具调用、RAG 检索、Prompt 构造、Markdown 流式生成和结构化结果校验。前端通过 SSE 实时接收这些事件，所以用户可以看到生成过程，而不是只等最终结果。
```

## 推荐展示截图

| 场景 | 文件 |
| --- | --- |
| 首页工作台 | `docs/images/travel-agent-home.png` |
| 结构化行程结果 | `docs/images/travel-agent-result.png` |
| 移动端适配 | `docs/images/travel-agent-mobile.png` |

这些截图已经在 README 的“项目截图”小节引用。

## 面试官可能追问

### 为什么演示时不用真实模型 Key？

项目默认是 mock / demo 模式，目的是让评审方不配置真实 Key 也能跑通完整链路。真实模型服务可以通过环境变量配置：

```powershell
$env:TRAVEL_AI_BASE_URL="http://localhost:8100"
$env:TRAVEL_AI_API_KEY="your-api-key"
$env:TRAVEL_AI_MODEL="your-model"
$env:TRAVEL_AI_MODE="real"
```

### mock 模式是不是没有技术含量？

mock 只替代外部模型和工具返回，系统链路仍然是真实的：SSE 事件、Agent Trace、工具抽象、结构化结果、数据库持久化、历史记录和导出都是真实执行。这样可以保证本地演示稳定，也方便后续替换真实 provider。

### 为什么有 `localhost` 和 `127.0.0.1` 的 CORS 配置？

本地开发时浏览器可能从 `http://localhost:39218` 或 `http://127.0.0.1:39218` 打开前端，它们对浏览器来说是不同 origin。后端同时允许这两个开发源，能避免演示时因为打开方式不同导致 CORS 失败。

### 如果现场生成失败怎么办？

先看三点：

1. 后端是否监听 `39217`。
2. 前端是否打开 `39218`。
3. 浏览器控制台是否有 CORS 或网络错误。

如果现场网络或环境不稳定，可以直接展示 README 截图，并按 [面试项目卡片](interview-project-card.md) 讲架构和链路。

## 演示后补充

演示结束后可以补一句：

```text
当前项目重点是把 AI 生成做成可观察、可持久化、可扩展的业务流程。下一步我会优先接入真实天气或地图 API，并补 PDF 导出，让它更接近真实用户可用的旅行规划产品。
```

