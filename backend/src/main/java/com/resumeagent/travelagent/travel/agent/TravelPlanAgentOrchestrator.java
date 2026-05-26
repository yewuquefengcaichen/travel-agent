package com.resumeagent.travelagent.travel.agent;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import com.resumeagent.travelagent.travel.TravelJsonCodec;
import com.resumeagent.travelagent.travel.TravelPlanRecord;
import com.resumeagent.travelagent.travel.TravelPlanRecordRepository;
import com.resumeagent.travelagent.travel.TravelPlanRequest;
import com.resumeagent.travelagent.travel.TravelPlanStatus;
import com.resumeagent.travelagent.travel.TravelPromptFactory;
import com.resumeagent.travelagent.travel.model.AgentStepRecord;
import com.resumeagent.travelagent.travel.model.ToolCallRecord;
import com.resumeagent.travelagent.travel.model.TravelPlanStreamEvent;
import com.resumeagent.travelagent.travel.model.TravelPlanStructuredResult;
import com.resumeagent.travelagent.travel.rag.TravelKnowledgeService;
import com.resumeagent.travelagent.travel.rag.TravelKnowledgeSnippet;
import com.resumeagent.travelagent.travel.tools.BudgetEstimateToolInput;
import com.resumeagent.travelagent.travel.tools.BudgetEstimateToolOutput;
import com.resumeagent.travelagent.travel.tools.PoiSearchToolInput;
import com.resumeagent.travelagent.travel.tools.PoiSearchToolOutput;
import com.resumeagent.travelagent.travel.tools.TransportAdviceToolInput;
import com.resumeagent.travelagent.travel.tools.TransportAdviceToolOutput;
import com.resumeagent.travelagent.travel.tools.TravelTool;
import com.resumeagent.travelagent.travel.tools.WeatherToolInput;
import com.resumeagent.travelagent.travel.tools.WeatherToolOutput;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;
import reactor.core.scheduler.Schedulers;

@Service
public class TravelPlanAgentOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(TravelPlanAgentOrchestrator.class);
    private static final int ERROR_MESSAGE_MAX_LENGTH = 1000;

    private final ChatModel chatModel;
    private final TravelPromptFactory promptFactory;
    private final TravelPlanRecordRepository recordRepository;
    private final TravelJsonCodec jsonCodec;
    private final TravelKnowledgeService knowledgeService;
    private final TravelPlanStructuredResultFactory structuredResultFactory;
    private final TravelPlanStructuredResultValidator structuredResultValidator;
    private final TravelTool<WeatherToolInput, WeatherToolOutput> weatherTool;
    private final TravelTool<PoiSearchToolInput, PoiSearchToolOutput> poiSearchTool;
    private final TravelTool<BudgetEstimateToolInput, BudgetEstimateToolOutput> budgetEstimateTool;
    private final TravelTool<TransportAdviceToolInput, TransportAdviceToolOutput> transportAdviceTool;
    private final String apiKey;
    private final String aiMode;

    public TravelPlanAgentOrchestrator(
            ChatModel chatModel,
            TravelPromptFactory promptFactory,
            TravelPlanRecordRepository recordRepository,
            TravelJsonCodec jsonCodec,
            TravelKnowledgeService knowledgeService,
            TravelPlanStructuredResultFactory structuredResultFactory,
            TravelPlanStructuredResultValidator structuredResultValidator,
            TravelTool<WeatherToolInput, WeatherToolOutput> weatherTool,
            TravelTool<PoiSearchToolInput, PoiSearchToolOutput> poiSearchTool,
            TravelTool<BudgetEstimateToolInput, BudgetEstimateToolOutput> budgetEstimateTool,
            TravelTool<TransportAdviceToolInput, TransportAdviceToolOutput> transportAdviceTool,
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            @Value("${travel.ai.mode:auto}") String aiMode
    ) {
        this.chatModel = chatModel;
        this.promptFactory = promptFactory;
        this.recordRepository = recordRepository;
        this.jsonCodec = jsonCodec;
        this.knowledgeService = knowledgeService;
        this.structuredResultFactory = structuredResultFactory;
        this.structuredResultValidator = structuredResultValidator;
        this.weatherTool = weatherTool;
        this.poiSearchTool = poiSearchTool;
        this.budgetEstimateTool = budgetEstimateTool;
        this.transportAdviceTool = transportAdviceTool;
        this.apiKey = apiKey;
        this.aiMode = aiMode;
    }

    public Flux<TravelPlanStreamEvent> streamPlan(TravelPlanRequest request) {
        return Flux.<TravelPlanStreamEvent>create(sink -> {
                    WorkflowContext context = new WorkflowContext(request, sink);
                    sink.onCancel(() -> markCancelled(context));
                    Schedulers.boundedElastic().schedule(() -> runWorkflow(context));
                })
                .onBackpressureBuffer();
    }

    private void runWorkflow(WorkflowContext context) {
        try {
            createRecord(context);
            if (context.cancelled.get()) {
                markCancelled(context);
                return;
            }
            emit(context, "PLAN_STARTED", null, TravelPlanStatus.GENERATING, null, null, null, null);

            AgentStepRecord validateStep = startStep(context, "validate_request", "参数校验", "检查表单字段、天数和长度限制", jsonCodec.toJson(context.request));
            completeStep(context, validateStep, "参数校验通过", null);
            emit(context, "REQUEST_VALIDATED", null, TravelPlanStatus.GENERATING, null, null, null, null);

            AgentStepRecord intentStep = startStep(context, "analyze_intent", "用户意图分析", "提取旅行节奏、兴趣和约束", null);
            TravelIntent intent = analyzeTravelIntent(context.request);
            completeStep(context, intentStep, "已识别为" + intent.pace() + "节奏，风险等级：" + intent.riskLevel(), jsonCodec.toJson(intent));

            WeatherToolOutput weather = callTool(context, weatherTool, new WeatherToolInput(context.request.destination(), context.request.days(), null));
            PoiSearchToolOutput poi = callTool(context, poiSearchTool, new PoiSearchToolInput(context.request.destination(), context.request.interests(), context.request.days(), context.request.companions()));
            TransportAdviceToolOutput transport = callTool(context, transportAdviceTool, new TransportAdviceToolInput(context.request.departureCity(), context.request.destination(), context.request.days()));
            BudgetEstimateToolOutput budget = callTool(context, budgetEstimateTool, new BudgetEstimateToolInput(context.request.destination(), context.request.days(), context.request.budget(), context.request.companions(), context.request.travelStyle()));

            AgentStepRecord ragStep = startStep(context, "retrieve_knowledge", "RAG 检索旅行知识库", "根据目的地、兴趣和同行人检索本地知识片段", null);
            List<TravelKnowledgeSnippet> snippets = knowledgeService.retrieve(context.request);
            ToolCallRecord ragCall = completedToolRecord(
                    "TravelKnowledgeService",
                    jsonCodec.toJson(context.request),
                    jsonCodec.toJson(snippets),
                    null,
                    LocalDateTime.now(),
                    LocalDateTime.now()
            );
            context.toolCalls.add(ragCall);
            emit(context, "TOOL_CALL_COMPLETED", null, TravelPlanStatus.GENERATING, null, ragCall, null, null);
            completeStep(context, ragStep, "命中 " + snippets.size() + " 个知识片段", jsonCodec.toJson(snippets));

            AgentStepRecord promptStep = startStep(context, "build_prompt", "构造 Agent Prompt", "合并用户需求、工具结果和 RAG 上下文", null);
            String promptText = promptFactory.agentMarkdownPrompt(
                    context.request,
                    summarize(weather),
                    summarize(poi),
                    summarize(transport),
                    summarize(budget),
                    snippets
            );
            completeStep(context, promptStep, "Prompt 已构造，敏感配置未进入上下文", jsonCodec.toJson(List.of("weather", "poi", "transport", "budget", "rag")));

            AgentStepRecord markdownStep = startStep(context, "stream_markdown_plan", "生成 Markdown 旅行计划", "调用模型或 mock 生成器并流式返回", null);
            streamMarkdown(context, promptText, weather, poi, transport, budget, snippets);
            if (context.cancelled.get() || context.finalized.get()) {
                return;
            }
            completeStep(context, markdownStep, "Markdown 生成完成", null);
            emit(context, "MARKDOWN_COMPLETED", null, TravelPlanStatus.GENERATING, null, null, null, null);

            emit(context, "STRUCTURED_RESULT_STARTED", null, TravelPlanStatus.GENERATING, null, null, null, null);
            AgentStepRecord structuredStep = startStep(context, "generate_structured_result", "生成结构化结果", "将工具结果和 Markdown 汇总为稳定 JSON", null);
            TravelPlanStructuredResult structuredResult = structuredResultFactory.create(context.request, weather, poi, transport, budget);
            structuredResultValidator.validate(structuredResult);
            context.structuredResult.set(structuredResult);
            completeStep(context, structuredStep, "结构化结果校验通过", null);
            emit(context, "STRUCTURED_RESULT_COMPLETED", null, TravelPlanStatus.GENERATING, null, null, structuredResult, null);

            saveCompleted(context);
            context.finalized.set(true);
            emit(context, "PLAN_PERSISTED", null, TravelPlanStatus.COMPLETED, null, null, structuredResult, null);
            emit(context, "PLAN_COMPLETED", null, TravelPlanStatus.COMPLETED, null, null, structuredResult, null);
            context.sink.complete();
        } catch (Exception ex) {
            markFailed(context, ex);
        }
    }

    private void createRecord(WorkflowContext context) {
        TravelPlanRecord record = TravelPlanRecord.generating(context.request);
        record.setRequestJson(jsonCodec.toJson(context.request));
        record.setAgentTraceJson("[]");
        record.setToolCallsJson("[]");
        record.setStructuredResultJson(null);
        context.record.set(recordRepository.save(record).block());
    }

    private TravelIntent analyzeTravelIntent(TravelPlanRequest request) {
        List<String> tags = splitTags(request.interests());
        List<String> constraints = new ArrayList<>();
        if (request.travelStyle().contains("轻松")) {
            constraints.add("低强度");
        }
        if (request.budget().contains("800") || request.budget().contains("1500")) {
            constraints.add("预算敏感");
        }
        if (request.companions().contains("亲子") || request.companions().contains("家庭")) {
            constraints.add("需要休息和安全冗余");
        }
        String pace = request.travelStyle().contains("特种兵") ? "高强度" : request.travelStyle().contains("深度") ? "深度体验" : "轻松";
        String risk = constraints.contains("预算敏感") || constraints.contains("需要休息和安全冗余") ? "MEDIUM" : "LOW";
        return new TravelIntent("城市/区域旅行", pace, tags, constraints, risk);
    }

    private <I, O> O callTool(WorkflowContext context, TravelTool<I, O> tool, I input) {
        LocalDateTime startedAt = LocalDateTime.now();
        ToolCallRecord started = new ToolCallRecord(tool.getName(), "RUNNING", jsonCodec.toJson(input), null, null, startedAt, null, 0);
        context.toolCalls.add(started);
        emit(context, "TOOL_CALL_STARTED", null, TravelPlanStatus.GENERATING, null, started, null, null);

        try {
            O output = tool.execute(input);
            LocalDateTime completedAt = LocalDateTime.now();
            ToolCallRecord completed = completedToolRecord(tool.getName(), jsonCodec.toJson(input), jsonCodec.toJson(output), null, startedAt, completedAt);
            replaceToolRecord(context, started, completed);
            emit(context, "TOOL_CALL_COMPLETED", null, TravelPlanStatus.GENERATING, null, completed, null, null);
            persistProgress(context);
            return output;
        } catch (Exception ex) {
            LocalDateTime completedAt = LocalDateTime.now();
            ToolCallRecord failed = completedToolRecord(tool.getName(), jsonCodec.toJson(input), null, safeErrorMessage(ex), startedAt, completedAt);
            replaceToolRecord(context, started, failed);
            emit(context, "TOOL_CALL_FAILED", null, TravelPlanStatus.GENERATING, null, failed, null, safeErrorMessage(ex));
            persistProgress(context);
            return null;
        }
    }

    private AgentStepRecord startStep(WorkflowContext context, String stepKey, String title, String message, String payloadJson) {
        AgentStepRecord step = AgentStepRecord.started(stepKey, title, message, payloadJson);
        context.agentTrace.add(step);
        emit(context, "AGENT_STEP_STARTED", null, TravelPlanStatus.GENERATING, step, null, null, null);
        persistProgress(context);
        return step;
    }

    private void completeStep(WorkflowContext context, AgentStepRecord started, String message, String payloadJson) {
        AgentStepRecord completed = started.completed(message, payloadJson);
        replaceStep(context, started, completed);
        emit(context, "AGENT_STEP_COMPLETED", null, TravelPlanStatus.GENERATING, completed, null, null, null);
        persistProgress(context);
    }

    private void streamMarkdown(
            WorkflowContext context,
            String promptText,
            WeatherToolOutput weather,
            PoiSearchToolOutput poi,
            TransportAdviceToolOutput transport,
            BudgetEstimateToolOutput budget,
            List<TravelKnowledgeSnippet> snippets
    ) {
        Iterable<String> chunks = isMockMode()
                ? mockMarkdownChunks(context.request, weather, poi, transport, budget, snippets)
                : realModelChunks(promptText);

        for (String chunk : chunks) {
            if (context.cancelled.get()) {
                return;
            }
            context.markdown.append(chunk);
            emit(context, "LLM_DELTA", chunk, TravelPlanStatus.GENERATING, null, null, null, null);
            if (isMockMode()) {
                sleep(120);
            }
        }
    }

    private Iterable<String> realModelChunks(String promptText) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage(promptFactory.systemPrompt()),
                new UserMessage(promptText)
        ));
        return chatModel.stream(prompt)
                .map(this::extractText)
                .filter(StringUtils::hasText)
                .toIterable();
    }

    private Iterable<String> mockMarkdownChunks(
            TravelPlanRequest request,
            WeatherToolOutput weather,
            PoiSearchToolOutput poi,
            TransportAdviceToolOutput transport,
            BudgetEstimateToolOutput budget,
            List<TravelKnowledgeSnippet> snippets
    ) {
        List<String> chunks = new ArrayList<>();
        chunks.add("# " + request.destination() + " " + request.days() + " 日 AI 旅行计划\n\n");
        chunks.add("## Agent 判断\n\n");
        chunks.add("- 出发：" + request.departureCity() + "\n");
        chunks.add("- 同行：" + request.companions() + "\n");
        chunks.add("- 偏好：" + request.interests() + "\n");
        chunks.add("- 节奏：" + request.travelStyle() + "\n\n");
        chunks.add("## 工具结果摘要\n\n");
        chunks.add("- 天气：" + summarize(weather) + "\n");
        chunks.add("- 交通：" + summarize(transport) + "\n");
        chunks.add("- 景点：" + summarize(poi) + "\n");
        chunks.add("- 预算：" + summarize(budget) + "\n");
        chunks.add("- RAG：命中 " + snippets.size() + " 个本地旅行知识片段\n\n");
        for (int day = 1; day <= request.days(); day++) {
            chunks.add("## Day " + day + "\n\n");
            chunks.add("上午安排核心街区或室内备选，下午按同片区继续体验，晚上以本地餐饮和轻量夜景收尾。\n\n");
            chunks.add("交通上避免同一天跨区跳点，预算按餐饮、交通、门票和机动金拆分。\n\n");
        }
        chunks.add("## 风险和备选\n\n");
        chunks.add("热门景点建议提前预约；天气不稳定时优先切换到博物馆、商圈、咖啡街区等室内方案。\n");
        return chunks;
    }

    private void saveCompleted(WorkflowContext context) {
        if (context.cancelled.get() || context.finalized.get()) {
            return;
        }
        TravelPlanRecord record = context.record.get();
        if (record == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        record.setStatus(TravelPlanStatus.COMPLETED);
        record.setContent(context.markdown.toString());
        record.setStructuredResultJson(jsonCodec.toJson(context.structuredResult.get()));
        record.setAgentTraceJson(jsonCodec.toJson(context.agentTrace));
        record.setToolCallsJson(jsonCodec.toJson(context.toolCalls));
        record.setErrorMessage(null);
        record.setUpdatedAt(now);
        record.setCompletedAt(now);
        context.record.set(recordRepository.save(record).block());
    }

    private void persistProgress(WorkflowContext context) {
        TravelPlanRecord record = context.record.get();
        if (record == null || context.finalized.get()) {
            return;
        }
        record.setContent(context.markdown.toString());
        record.setAgentTraceJson(jsonCodec.toJson(context.agentTrace));
        record.setToolCallsJson(jsonCodec.toJson(context.toolCalls));
        record.setUpdatedAt(LocalDateTime.now());
        try {
            context.record.set(recordRepository.save(record).block());
        } catch (Exception ex) {
            log.warn("保存 Agent 进度失败，recordId={}", record.getId(), ex);
        }
    }

    private void markCancelled(WorkflowContext context) {
        context.cancelled.set(true);
        TravelPlanRecord record = context.record.get();
        if (record == null) {
            return;
        }
        if (!context.finalized.compareAndSet(false, true)) {
            return;
        }
        record.setStatus(TravelPlanStatus.CANCELLED);
        record.setContent(context.markdown.toString());
        record.setAgentTraceJson(jsonCodec.toJson(context.agentTrace));
        record.setToolCallsJson(jsonCodec.toJson(context.toolCalls));
        record.setErrorMessage("客户端中断了流式连接");
        record.setUpdatedAt(LocalDateTime.now());
        try {
            context.record.set(recordRepository.save(record).block());
        } catch (Exception ex) {
            log.warn("保存取消状态失败，recordId={}", record.getId(), ex);
        }
    }

    private void markFailed(WorkflowContext context, Exception ex) {
        if (!context.finalized.compareAndSet(false, true)) {
            return;
        }
        String message = safeErrorMessage(ex);
        TravelPlanRecord record = context.record.get();
        if (record != null) {
            record.setStatus(TravelPlanStatus.FAILED);
            record.setContent(context.markdown.toString());
            record.setAgentTraceJson(jsonCodec.toJson(context.agentTrace));
            record.setToolCallsJson(jsonCodec.toJson(context.toolCalls));
            record.setErrorMessage(message);
            record.setUpdatedAt(LocalDateTime.now());
            context.record.set(recordRepository.save(record).block());
        }
        emit(context, "PLAN_FAILED", null, TravelPlanStatus.FAILED, null, null, null, message);
        context.sink.complete();
    }

    private void emit(
            WorkflowContext context,
            String type,
            String delta,
            String status,
            AgentStepRecord step,
            ToolCallRecord toolCall,
            TravelPlanStructuredResult structuredResult,
            String error
    ) {
        if (context.cancelled.get()) {
            return;
        }
        Long recordId = context.record.get() == null ? null : context.record.get().getId();
        context.sink.next(TravelPlanStreamEvent.of(type, recordId, delta, status, step, toolCall, structuredResult, error));
    }

    private ToolCallRecord completedToolRecord(
            String toolName,
            String inputJson,
            String outputJson,
            String errorMessage,
            LocalDateTime startedAt,
            LocalDateTime completedAt
    ) {
        return new ToolCallRecord(
                toolName,
                errorMessage == null ? "COMPLETED" : "FAILED",
                inputJson,
                outputJson,
                errorMessage,
                startedAt,
                completedAt,
                Duration.between(startedAt, completedAt).toMillis()
        );
    }

    private void replaceStep(WorkflowContext context, AgentStepRecord oldStep, AgentStepRecord newStep) {
        int index = context.agentTrace.indexOf(oldStep);
        if (index >= 0) {
            context.agentTrace.set(index, newStep);
        }
    }

    private void replaceToolRecord(WorkflowContext context, ToolCallRecord oldRecord, ToolCallRecord newRecord) {
        int index = context.toolCalls.indexOf(oldRecord);
        if (index >= 0) {
            context.toolCalls.set(index, newRecord);
        }
    }

    private List<String> splitTags(String input) {
        if (!StringUtils.hasText(input)) {
            return List.of();
        }
        return List.of(input.split("[、,，；;\\s]+")).stream()
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
    }

    private String summarize(Object value) {
        if (value == null) {
            return "工具不可用，使用保守假设";
        }
        String json = jsonCodec.toJson(value).replaceAll("\\s+", " ");
        return json.length() <= 500 ? json : json.substring(0, 500) + "...";
    }

    private String extractText(ChatResponse response) {
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return "";
        }
        String text = response.getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    private String safeErrorMessage(Throwable ex) {
        String message = ex.getMessage();
        if (!StringUtils.hasText(message)) {
            message = ex.getClass().getSimpleName();
        }
        String safe = message.replaceAll("(?i)sk-[a-z0-9_-]+", "sk-***");
        return safe.length() <= ERROR_MESSAGE_MAX_LENGTH ? safe : safe.substring(0, ERROR_MESSAGE_MAX_LENGTH);
    }

    private boolean isMockMode() {
        if ("mock".equalsIgnoreCase(aiMode) || "demo".equalsIgnoreCase(aiMode)) {
            return true;
        }
        if ("real".equalsIgnoreCase(aiMode) || "openai".equalsIgnoreCase(aiMode) || "openai_compatible".equalsIgnoreCase(aiMode)) {
            return false;
        }
        return !StringUtils.hasText(apiKey)
                || Objects.equals(apiKey, "demo-key");
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private static final class WorkflowContext {
        private final TravelPlanRequest request;
        private final FluxSink<TravelPlanStreamEvent> sink;
        private final AtomicReference<TravelPlanRecord> record = new AtomicReference<>();
        private final StringBuilder markdown = new StringBuilder();
        private final List<AgentStepRecord> agentTrace = new ArrayList<>();
        private final List<ToolCallRecord> toolCalls = new ArrayList<>();
        private final AtomicReference<TravelPlanStructuredResult> structuredResult = new AtomicReference<>();
        private final AtomicBoolean cancelled = new AtomicBoolean(false);
        private final AtomicBoolean finalized = new AtomicBoolean(false);

        private WorkflowContext(TravelPlanRequest request, FluxSink<TravelPlanStreamEvent> sink) {
            this.request = request;
            this.sink = sink;
        }
    }
}
