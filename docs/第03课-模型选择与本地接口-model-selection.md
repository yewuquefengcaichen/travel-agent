# 第 03 课：模型选择与本地接口（Model Selection）

当前项目默认调用你的本地模型服务：

```text
http://localhost:8100
```

认证 Key：

```text
demo-key
```

默认模型：

```text
gpt-5.4
```

## 为什么不用最小模型

旅行规划不是简单问答，它需要同时考虑：

- 出发地
- 目的地
- 天数
- 预算
- 同行人
- 兴趣偏好
- 行程节奏
- 交通建议
- 餐饮建议
- 避坑提醒
- 雨天备选方案

小模型能跑，但更容易出现：

- 行程泛泛而谈
- 预算拆分不准
- 景点顺序混乱
- 每天安排太满
- 输出格式不稳定

所以默认用 `gpt-5.4`，更适合做高质量旅行规划。

## 为什么不默认用最强模型

你的本地模型列表里有 `gpt-5.5`。

它可能效果更强，但默认用它有两个问题：

1. 生成更慢，页面会等很久。
2. 开发调试成本更高，每改一次都要等更久。

所以更稳的策略是：

```text
日常开发：gpt-5.4
快速调试：gpt-5.4-mini
高质量演示：gpt-5.5
```

## 怎么临时切换模型

PowerShell：

```powershell
$env:TRAVEL_AI_MODEL="gpt-5.5"
```

然后重启后端：

```powershell
cd backend
mvn spring-boot:run
```

如果要切回默认：

```powershell
$env:TRAVEL_AI_MODEL="gpt-5.4"
```

## 当前项目里的配置在哪里

文件：

```text
backend/src/main/resources/application.yml
```

核心配置：

```yaml
spring:
  ai:
    openai:
      base-url: ${TRAVEL_AI_BASE_URL:http://localhost:8100}
      api-key: ${TRAVEL_AI_API_KEY:demo-key}
      chat:
        options:
          model: ${TRAVEL_AI_MODEL:gpt-5.4}
          temperature: 0.7
```

翻译成人话：

```text
如果你没有手动设置环境变量，项目默认调用 http://localhost:8100。
如果你没有手动设置 API Key，项目默认使用 demo-key，并走 mock / demo 链路。
如果你没有手动设置模型，项目默认使用 gpt-5.4。
```

## 你面试时可以怎么说

可以这样讲：

```text
这个项目使用 Spring AI 接入 OpenAI 兼容的大模型服务。
我没有把模型地址和 Key 写死在代码里，而是放在 application.yml 中，并支持通过环境变量覆盖。
默认模型选择 gpt-5.4，是为了在生成质量和响应速度之间做平衡。
如果只是开发调试，可以切换到 gpt-5.4-mini。
如果要做高质量演示，可以切换到 gpt-5.5。
```
