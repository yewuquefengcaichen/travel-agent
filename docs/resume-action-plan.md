# 简历完善执行清单

这份清单用于把当前项目材料真正落到简历里。先按岗位方向选版本，再补个人信息、项目链接和证据截图。

## 现在项目做到哪里

当前项目已经达到可写进简历的 baseline：

- 已发布 `v0.1.0` baseline。
- 前端有可交互工作台：需求输入、SSE 流式输出、Agent Trace、Tool Console、结构化 Day 行程、历史回显、导出入口。
- 后端有完整链路：Spring Boot WebFlux 接口、Spring AI 模型配置、Agent 编排、工具抽象、RAG 检索、结构化结果校验、R2DBC + H2 持久化、Markdown / JSON 导出。
- 工程化材料完整：README、Docker、GitHub Actions、测试、SSE 协议、结构化输出、工具系统、架构文档、简历包装和面试项目卡片。
- 当前增强中的前端展示项包括本地图片资源、主题持久化、活动图片匹配和路线预览。

## 简历上推荐怎么放

### 投 Java 后端 / AI 应用开发

优先强调：

- Spring Boot WebFlux + SSE 流式接口。
- Spring AI / OpenAI 兼容模型配置。
- Agent 编排和工具抽象。
- R2DBC + H2 任务持久化。
- 集成测试、Docker、CI。

建议使用 [简历包装](resume-packaging.md) 里的“版本 A：Java 后端 / AI Agent 岗”。

### 投前后端全栈 / 应用开发

优先强调：

- Vue 3 三主题工作台。
- SSE 实时渲染 Agent Trace 和模型增量输出。
- 结构化行程画布、历史回显和导出。
- 后端 Agent 工作流和数据持久化。

建议使用 [简历包装](resume-packaging.md) 里的“版本 B：前后端全栈 / 作品集岗”。

### 投校招 / 实习

优先强调：

- 独立完成前后端完整链路。
- 把 AI 生成从一次性调用升级为可追踪任务。
- 能解释为什么用 SSE、为什么做结构化输出、为什么要存历史。
- 项目可运行、可测试、可展示。

建议使用一段式简短版，再在面试中按 [面试项目卡片](interview-project-card.md) 展开。

## 简历条目推荐位置

```text
项目经历
AI 旅行规划智能体系统 | 个人项目 | 2026.05 - 2026.05
技术栈：Vue 3、Spring Boot WebFlux、Spring AI、R2DBC、H2、SSE、Docker
```

如果简历空间紧张，保留 3 条即可：

```text
- 基于 Spring Boot WebFlux 和 Spring AI 实现旅行规划 Agent 后端，支持 SSE 流式生成、Agent Trace、工具调用编排和结构化结果输出。
- 将一次 AI 生成抽象为可持久化任务，使用 R2DBC + H2 保存用户输入、模型输出、状态、Trace 和工具调用，支持历史回显与 Markdown / JSON 导出。
- 基于 Vue 3 构建三主题工作台，展示需求表单、流式结果、工具状态、结构化 Day 行程和路线预览，并补充 Docker、CI、README 与测试。
```

## 投递前需要补齐的信息

| 项 | 是否必须 | 当前状态 | 处理建议 |
| --- | --- | --- | --- |
| GitHub 仓库地址 | 必须 | 未在文档中固定 | 简历里放公开仓库或私有展示链接 |
| 在线演示地址 | 可选 | 当前未确认 | 没部署就不要写“已上线” |
| 项目截图 | 强烈建议 | 已整理 3 张 | 已放到 `docs/images/`，README 已引用 |
| 测试结果 | 建议 | 已验证通过 | 简历不必写命令，面试可说 `mvn test` 和 `npm run build` 通过 |
| 真实 API 接入 | 可选 | 当前主要 mock / demo | 简历不要写成已接入真实天气/地图 API |
| 个人职责 | 必须 | 可写独立完成 | 如果是个人项目，直接写“独立设计并实现” |

## 作品集截图清单

已整理 3 张截图：

1. `docs/images/travel-agent-home.png`：首页工作台，能看到输入表单、结果区和右侧 Agent 信息。
2. `docs/images/travel-agent-result.png`：结构化结果，能看到 Day 行程、预算、活动卡片和路线预览。
3. `docs/images/travel-agent-mobile.png`：移动端适配，证明页面可在窄屏展示。

后续如果继续完善，可以再补一张“生成中状态”或“历史记录详情”截图。

## 面试前 10 分钟复习顺序

1. 先看 [项目演示流程](demo-walkthrough.md)，确认启动命令、点击路径和截图位置。
2. 再看 [面试项目卡片](interview-project-card.md) 的 30 秒版本和 2 分钟版本。
3. 然后看 [项目架构与请求链路](project-architecture.md) 的架构图和核心请求链路。
4. 最后看 [简历包装](resume-packaging.md) 的“不建议夸大的点”。

## 下一步最值得做的工程增强

如果还想让简历更强，优先级如下：

1. 补一张“生成中状态”或“历史记录详情”截图，让演示流程更完整。
2. 增加 PDF 导出能力，形成更容易被理解的产品闭环。
3. 接入一个真实天气或地图 API，证明工具 provider 可替换。
4. 增加更多集成测试，覆盖工具失败、取消任务和导出边界。
