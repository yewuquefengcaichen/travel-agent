# Changelog

## v0.1.0 - Baseline

首个可公开展示的 baseline 版本。

### Added

- Vue 3 前端三主题工作台：Atlas 明亮、Voyage 暗黑、BEAST 作战。
- 左输入、中结果、右辅助的旅行规划布局。
- Day 分组的结构化行程时间线展示。
- Agent Trace、Tool Console、Copilot 辅助信息区。
- Spring Boot WebFlux 后端 SSE 生成接口。
- Agent 编排、mock 工具、RAG 检索、结构化结果校验。
- H2 持久化历史记录与详情恢复。
- Markdown / JSON 导出。
- GitHub Actions 前后端构建检查。

### Security

- 默认使用 `demo-key` 和 mock / demo 链路。
- `.gitignore` 排除本地环境变量、日志、数据库、构建产物和浏览器调试产物。
- README 明确说明真实 Key 只能放在后端环境变量，不得提交到仓库。
