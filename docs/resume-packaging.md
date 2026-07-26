# AI 旅行规划智能体系统：简历包装

本文按当前仓库真实状态整理，可直接用于完善简历、作品集 README、面试讲解稿。

简历完善步骤见 [简历完善执行清单](resume-action-plan.md)，配套架构说明见 [项目架构与请求链路](project-architecture.md)，面试复盘材料见 [面试项目卡片](interview-project-card.md)。

## 当前进度

项目已经完成 `v0.1.0` baseline，并具备可本地运行、可测试、可展示的完整链路：

- 前端：Vue 3 + Vite 三主题旅行规划工作台，支持需求输入、SSE 流式结果、Agent Trace、工具调用状态、结构化 Day 行程、历史记录回显。
- 后端：Spring Boot WebFlux + Spring AI，提供旅行计划生成、历史查询、详情恢复、Markdown / JSON 导出接口。
- Agent 编排：已拆分意图分析、天气、POI、交通、预算、RAG、本地知识检索、结构化结果生成与校验等步骤。
- 数据持久化：R2DBC + H2 保存用户输入、生成状态、模型输出、Trace、工具调用和错误信息。
- 工程化：README、Dockerfile、docker-compose、GitHub Actions、后端测试和前端构建均已具备。

当前未提交的前端增强集中在展示体验：

- 将远程图片替换为本地旅行图片资源，避免演示时依赖外部图片源。
- 增加主题选择本地持久化，刷新页面后保留 Atlas / Voyage / BEAST 模式。
- 优化活动图片匹配规则，让城市、火锅、索道、高铁、博物馆、夜市、自然景点等内容更贴合。
- 新增 Day 级路线预览卡片，用轻量 SVG 展示当天行程停靠点和路线摘要。

已验证命令：

```powershell
cd frontend
npm run build

cd backend
mvn test
```

验证结果：前端生产构建成功；后端 6 个测试通过。

## 简历项目名

AI 旅行规划智能体系统

## 简历描述：精简版

基于 Spring Boot WebFlux、Spring AI 和 Vue 3 开发 AI 旅行规划智能体系统，支持用户输入出发地、目的地、预算、同行人和兴趣偏好，通过 SSE 流式返回旅行计划，并在前端展示 Agent Trace、工具调用状态和结构化 Day 行程。系统将一次 AI 生成抽象为可持久化任务，支持历史记录、详情回显、Markdown / JSON 导出，以及天气、POI、交通、预算和 RAG 等工具化编排能力。

## 简历描述：项目经历版

独立设计并实现 AI 旅行规划智能体系统，负责前后端完整链路开发。前端基于 Vue 3 构建三主题工作台，实现需求表单、SSE 流式输出、Agent Trace、工具调用面板、结构化行程画布和历史记录回显；后端基于 Spring Boot WebFlux、Spring AI、R2DBC 和 H2 实现生成任务管理、工具编排、RAG 知识检索、结构化结果校验、历史持久化与导出接口。项目支持 mock / demo 模式本地运行，具备 Docker 化、CI 构建检查和自动化测试，可作为 AI Agent 产品 Demo 与作品集项目展示。

## 简历亮点

1. 设计 SSE 流式生成链路，将长耗时 AI 生成过程拆成 `trace / tool / delta / structured_result / done` 等事件，提升前端反馈速度和过程可观察性。
2. 将一次旅行计划生成抽象为带状态的任务，通过 `GENERATING / COMPLETED / FAILED / CANCELLED` 管理生成生命周期，并持久化用户输入、模型输出、Trace、工具调用和错误信息。
3. 抽象天气、POI、交通、预算、RAG 等工具模块，使 Agent 编排从单次 Prompt 调用升级为可扩展的多步骤工作流。
4. 设计结构化输出模型和校验逻辑，将模型结果转成 Day 维度行程、活动、餐食、预算、风险提示等前端可渲染数据。
5. 基于 Vue 3 实现三主题工作台、历史记录恢复、导出入口和路线预览等展示能力，增强项目的作品集演示效果。
6. 配置环境变量、Docker、GitHub Actions、前后端构建与测试，让项目具备换机运行、持续验证和公开展示的工程完整度。

## 简历可粘贴版本

### 版本 A：Java 后端 / AI Agent 岗

```text
AI 旅行规划智能体系统 | Spring Boot WebFlux / Spring AI / Vue 3 / R2DBC / H2

- 基于 Spring Boot WebFlux 和 Spring AI 设计旅行规划 Agent 后端，支持 OpenAI 兼容模型配置、SSE 流式生成、任务状态管理和结构化结果输出。
- 将天气、POI、交通、预算、RAG 知识检索拆分为独立工具模块，通过 Agent 编排串联需求理解、工具调用、计划生成和结果校验流程。
- 使用 R2DBC + H2 持久化用户输入、生成状态、模型输出、Agent Trace、工具调用和错误信息，支持历史列表、详情回显、取消任务落库和 Markdown / JSON 导出。
- 编写集成测试覆盖流式生成、历史查询、详情恢复和导出接口，并补充 Docker、GitHub Actions、README 文档，保证项目可本地运行和持续验证。
```

### 版本 B：前后端全栈 / 作品集岗

```text
AI 旅行规划智能体系统 | Vue 3 / Spring Boot / Spring AI / SSE / R2DBC

- 独立完成 AI 旅行规划系统前后端开发，用户输入出发地、目的地、预算、同行人和兴趣偏好后，系统以 SSE 流式返回旅行计划。
- 前端基于 Vue 3 构建三主题工作台，实现需求表单、Agent Trace、工具调用面板、结构化 Day 行程、历史记录回显、导出入口和路线预览。
- 后端基于 Spring Boot WebFlux 实现流式接口、Agent 工具编排、RAG 本地知识检索、结构化输出校验、任务持久化和 Markdown / JSON 导出。
- 项目支持 mock / demo 模式、环境变量配置、Docker 本地运行和 CI 构建检查，适合无真实模型 Key 场景下进行完整演示。
```

### 版本 C：简短版

```text
AI 旅行规划智能体系统：基于 Spring Boot WebFlux、Spring AI 和 Vue 3 实现 AI Agent 旅行规划 Demo，支持 SSE 流式输出、Agent Trace、工具调用编排、结构化 Day 行程、历史持久化和 Markdown / JSON 导出；通过 R2DBC + H2 保存生成任务状态和结果，并提供 Docker、CI、测试与 README 文档，具备可运行、可验证、可展示的作品集完整度。
```

## 面试讲法

可以按这条主线讲：

```text
这个项目不是简单把大模型输出展示在页面上，而是把一次旅行规划拆成一个可追踪、可持久化、可恢复的 Agent 任务。
前端用 SSE 实时接收 Trace、工具调用和增量结果，后端用 Spring WebFlux 组织流式接口，并把生成过程、结构化结果和失败状态保存到数据库。
这样既能改善用户等待体验，也方便后续做重新生成、版本对比、收藏、PDF 导出和真实工具接入。
```

## 不建议夸大的点

- 当前天气、POI、交通、预算主要是 mock / demo 工具链路，简历里可以写“工具化编排”或“预留真实工具接入能力”，不要写成已经接入真实地图和天气商业 API。
- MCP 目前更适合作为后续扩展方向，不建议写成核心已落地能力。
- 如果没有线上地址，不要写“已部署上线”；可以写“支持 Docker 本地一键运行”。

## 下一步完善优先级

1. 补一张项目架构图或 README 截图，让简历和作品集更直观。
2. 给 README 增加“简历亮点 / 面试讲法”小节，方便招聘方快速看到技术价值。
3. 提供一份演示数据和截图，覆盖输入、流式生成、Trace、结构化结果、历史回显和导出。
4. 增加 PDF 导出或分享链接能力，这是简历上最容易被理解的产品闭环。
5. 若要冲更强的 Agent 项目表达，再接一个真实天气或地图服务，并保留 mock provider 作为本地降级方案。
