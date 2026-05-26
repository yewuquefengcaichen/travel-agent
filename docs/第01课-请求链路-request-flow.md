# 第 1 课：从点按钮到 AI 返回结果，项目到底发生了什么

你现在不用急着理解所有代码。先理解一条主线：

```text
用户填表单
-> 点击“生成规划”
-> 前端把表单变成 JSON
-> 前端请求后端接口
-> 后端 Controller 接收请求
-> 后端 Service 组织 Prompt
-> Spring AI 调用本地模型接口
-> 模型一段段返回文本
-> 后端用 SSE 一段段转发给前端
-> 前端把文本追加到页面上
```

这条线就是这个项目的第一条生命线。你只要先看懂它，就已经不是“完全不会”了。

## 1. 先理解页面在做什么

文件：

```text
frontend/src/App.vue
```

你先只看 3 块。

第一块是表单数据：

```js
const form = reactive({
  departureCity: '广州',
  destination: '成都',
  days: 3,
  budget: '3000 元以内',
  companions: '朋友',
  interests: '美食、城市漫步、拍照、博物馆',
  travelStyle: '轻松不赶路'
})
```

它的意思是：页面上那些输入框背后，有一个叫 `form` 的对象。

你在页面里改“目的地”，其实就是在改：

```js
form.destination
```

你在页面里改“预算”，其实就是在改：

```js
form.budget
```

第二块是点击按钮：

```html
<form class="planner-form" @submit.prevent="generatePlan">
```

它的意思是：用户点击“生成规划”按钮时，前端会执行 `generatePlan()` 这个函数。

第三块是发送请求：

```js
const response = await fetch('http://localhost:39217/api/travel-plans/stream', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify(form)
})
```

你可以把这段翻译成人话：

```text
前端对 http://localhost:39217/api/travel-plans/stream 发了一个 POST 请求。
请求内容是表单 form。
发送格式是 JSON。
```

`JSON.stringify(form)` 的意思是把前端对象变成 JSON 字符串。

比如原来的对象是：

```js
{
  destination: '成都',
  days: 3
}
```

发给后端时会变成：

```json
{
  "destination": "成都",
  "days": 3
}
```

## 2. 再理解后端入口 Controller

文件：

```text
backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanController.java
```

核心代码：

```java
@PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
public Flux<ServerSentEvent<String>> streamPlan(@Valid @RequestBody TravelPlanRequest request) {
    return travelPlanService.streamPlan(request)
            .map(content -> ServerSentEvent.builder(content).event("message").build())
            .concatWithValues(ServerSentEvent.builder("[DONE]").event("done").build());
}
```

先不要被 Java 语法吓到。它的意思是：

```text
当前端请求 /api/travel-plans/stream 时，
Spring Boot 会进入这个方法。
请求体 JSON 会被变成 TravelPlanRequest 对象。
然后 Controller 把任务交给 travelPlanService.streamPlan(request)。
```

Controller 的责任很简单：

```text
接请求
校验参数
调用 Service
把 Service 返回的内容包装成 SSE
```

你现在可以先记：

```text
Controller 不负责真正生成旅行计划。
Controller 只负责当入口。
```

## 3. TravelPlanRequest 是什么

文件：

```text
backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanRequest.java
```

它是后端用来接收前端 JSON 的对象。

前端发的是：

```json
{
  "departureCity": "广州",
  "destination": "成都",
  "days": 3,
  "budget": "3000 元以内",
  "companions": "朋友",
  "interests": "美食、城市漫步、拍照、博物馆",
  "travelStyle": "轻松不赶路"
}
```

后端接到后，会变成：

```java
TravelPlanRequest request
```

里面可以这样取值：

```java
request.destination()
request.days()
request.budget()
```

那些 `@NotBlank`、`@Min`、`@Max` 是校验规则。

比如：

```java
@NotBlank(message = "目的地不能为空")
String destination
```

意思是：目的地不能为空。

## 4. 真正干活的是 Service

文件：

```text
backend/src/main/java/com/resumeagent/travelagent/travel/TravelPlanService.java
```

你先看这个方法：

```java
public Flux<String> streamPlan(TravelPlanRequest request) {
    if (isMockMode()) {
        return streamMockPlan(request);
    }

    Prompt prompt = new Prompt(List.of(
            new SystemMessage(promptFactory.systemPrompt()),
            new UserMessage(promptFactory.userPrompt(request))
    ));

    return chatModel.stream(prompt)
            .map(this::extractText)
            .filter(StringUtils::hasText)
            .onErrorResume(ex -> Flux.just("\n\n生成失败：" + ex.getMessage()));
}
```

翻译成人话：

```text
如果当前是模拟模式，就返回假的旅行计划。
如果不是模拟模式，就开始调用真实大模型。
调用大模型前，先把用户需求变成 Prompt。
然后用 chatModel.stream(prompt) 流式调用模型。
模型返回一段，后端就取出一段文本。
如果出错，就返回“生成失败：错误原因”。
```

这里最重要的是这句：

```java
chatModel.stream(prompt)
```

它就是后端真正调用 AI 的地方。

`stream` 的意思是“流式返回”。

普通返回像这样：

```text
等 20 秒，一次性给你整篇旅行计划。
```

流式返回像这样：

```text
第 1 秒：返回标题
第 2 秒：返回 Day 1
第 3 秒：继续返回 Day 1
第 4 秒：返回 Day 2
```

所以页面看起来像 AI 正在一点点打字。

## 5. Prompt 是什么

文件：

```text
backend/src/main/java/com/resumeagent/travelagent/travel/TravelPromptFactory.java
```

Prompt 就是你发给 AI 的“任务说明”。

这里分成两类。

第一类是 System Prompt：

```text
你是一个专业的 AI 旅行规划智能体。
你的目标不是泛泛介绍城市，而是根据用户的出发地、天数、预算、同行人和兴趣偏好，生成可执行的旅行计划。
```

它的作用是给 AI 定身份、定规则。

第二类是 User Prompt：

```text
出发城市：广州
目的地：成都
旅行天数：3 天
预算：3000 元以内
同行人：朋友
兴趣偏好：美食、城市漫步、拍照、博物馆
旅行风格：轻松不赶路
```

它的作用是告诉 AI 当前用户到底要什么。

你可以先把 Prompt 理解成：

```text
写给 AI 的需求文档。
```

Prompt 写得越清楚，AI 结果越稳定。

## 6. SSE 是什么

SSE 全称是 Server-Sent Events。

你不用背英文。先理解成：

```text
后端可以不断往前端推送文本。
```

普通 HTTP 像这样：

```text
前端问一次，后端答一次，连接结束。
```

SSE 像这样：

```text
前端问一次，后端一直保持连接。
模型生成一点，后端推一点。
直到最后推一个 [DONE]。
```

后端这里把每一段文本包装成 SSE：

```java
ServerSentEvent.builder(content).event("message").build()
```

最后再发一个结束标记：

```java
ServerSentEvent.builder("[DONE]").event("done").build()
```

前端收到 `[DONE]`，就知道生成结束了。

## 7. 前端怎么接收 SSE

还是文件：

```text
frontend/src/App.vue
```

这里负责读流：

```js
const reader = body.getReader()
const decoder = new TextDecoder('utf-8')
```

你可以理解成：

```text
reader 负责从网络连接里一段一段读数据。
decoder 负责把二进制数据变成中文字符串。
```

每收到一段，就调用：

```js
appendSseEvent(event)
```

然后这句把文本追加到页面：

```js
result.value += data
```

`+=` 的意思是追加，不是覆盖。

所以 AI 每返回一段，页面就多显示一段。

## 8. 你应该按什么顺序理解

不要从 Java 语法开始硬啃。按这个顺序：

```text
第 1 步：看页面有哪些输入框
第 2 步：看 App.vue 里的 form
第 3 步：看 generatePlan() 怎么 fetch 后端
第 4 步：看 Controller 的接口路径
第 5 步：看 TravelPlanRequest 字段
第 6 步：看 Service 怎么组装 Prompt
第 7 步：看 PromptFactory 里面写给 AI 的话
第 8 步：看前端怎么把返回内容追加到 result
```

你每次只问自己一个问题：

```text
这一行代码在整条链路里负责哪一步？
```

不要一上来问：

```text
为什么 Java 要这么写？
为什么 Vue 要这么写？
为什么 Flux 是这个语法？
```

这些问题后面再补。

## 9. 你现在要能讲出来的第一版话术

面试时你可以先这样讲：

```text
这个项目第一阶段实现了一个 AI 旅行规划功能。
用户在前端填写出发城市、目的地、天数、预算、同行人和兴趣偏好。
前端把这些信息以 JSON 形式 POST 到后端。
后端 Controller 接收请求并做参数校验。
Service 把用户需求组装成 System Prompt 和 User Prompt。
然后通过 Spring AI 调用 OpenAI 兼容的大模型接口。
因为旅行计划生成时间比较长，所以我没有用普通一次性返回，而是用 SSE 做流式输出。
模型每生成一段内容，后端就通过 SSE 推给前端，前端收到后追加到页面上。
```

你现在先把这段话背熟，再回头看代码。这样代码会更容易看懂。

## 10. 后面怎么加功能

后面不要乱加。按这个顺序加：

```text
第 2 课：接入真实模型并看懂配置
第 3 课：保存旅行计划历史记录
第 4 课：给每次生成加任务状态
第 5 课：加入天气工具
第 6 课：加入景点搜索工具
第 7 课：让 AI 先拆任务，再调用工具，再生成最终计划
第 8 课：再讲这为什么叫 Agent
第 9 课：再考虑 RAG
第 10 课：最后再碰 MCP
```

这样做不会显得慢。相反，这是最适合你现在状态的方式。
