# 工具系统

统一接口：

```java
public interface TravelTool<I, O> {
    String getName();
    String getDescription();
    O execute(I input);
}
```

当前实现：

- `MockWeatherTool`
- `MockPoiSearchTool`
- `MockBudgetEstimateTool`
- `MockTransportAdviceTool`

配置：

```yaml
travel:
  tools:
    provider: mock
```

工具调用会被记录为 `ToolCallRecord`，包含工具名、状态、输入 JSON、输出 JSON、错误、开始时间、完成时间和耗时。历史详情会返回完整工具调用记录，前端工具卡直接由这些记录渲染。
