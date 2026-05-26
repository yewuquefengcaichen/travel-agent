package com.resumeagent.travelagent.travel;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.resumeagent.travelagent.travel.model.TravelPlanStreamEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.test.web.reactive.server.EntityExchangeResult;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "travel.ai.mode=mock",
                "spring.ai.openai.api-key=demo-key",
                "travel.tools.provider=mock",
                "spring.r2dbc.url=r2dbc:h2:mem:///travel_agent_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                "spring.sql.init.mode=always"
        }
)
@AutoConfigureWebTestClient(timeout = "30000")
class TravelPlanControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void createPlanShouldReturnCompletedStructuredResultAndPersistedTrace() {
        EntityExchangeResult<JsonNode> result = createPlan();
        JsonNode body = result.getResponseBody();

        assertCompletedPlan(body);
        assertThat(body.path("structuredResult").path("dailyPlans")).hasSize(3);
        assertThat(body.path("toolCalls").toString()).contains("TravelKnowledgeService");

        Long id = body.path("id").asLong();
        webTestClient.get()
                .uri("/api/travel-plans/{id}", id)
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .value(detail -> {
                    assertCompletedPlan(detail);
                    assertThat(detail.path("id").asLong()).isEqualTo(id);
                    assertThat(detail.path("agentTrace").toString()).contains("retrieve_knowledge");
                    assertThat(detail.path("toolCalls").toString()).contains("MockWeatherTool", "TravelKnowledgeService");
                });

        webTestClient.get()
                .uri("/api/travel-plans")
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .value(list -> assertThat(list.toString()).contains("\"id\":" + id, "\"status\":\"COMPLETED\""));
    }

    @Test
    void createPlanShouldRejectInvalidRequest() {
        Map<String, Object> invalid = Map.of(
                "departureCity", "上海",
                "destination", "",
                "days", 0,
                "budget", "3000元",
                "companions", "2人",
                "interests", "美食",
                "travelStyle", "轻松慢游"
        );

        webTestClient.post()
                .uri("/api/travel-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(invalid)
                .exchange()
                .expectStatus().isBadRequest();
    }

    @Test
    void streamPlanShouldEmitRealWorkflowEventsAndComplete() {
        List<ServerSentEvent<TravelPlanStreamEvent>> events = webTestClient.post()
                .uri("/api/travel-plans/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest())
                .exchange()
                .expectStatus().isOk()
                .returnResult(new ParameterizedTypeReference<ServerSentEvent<TravelPlanStreamEvent>>() {
                })
                .getResponseBody()
                .collectList()
                .block(Duration.ofSeconds(30));

        assertThat(events).isNotNull();
        String eventText = events.toString();
        assertThat(eventText)
                .contains("PLAN_STARTED")
                .contains("TOOL_CALL_STARTED")
                .contains("TOOL_CALL_COMPLETED")
                .contains("STRUCTURED_RESULT_COMPLETED")
                .contains("PLAN_PERSISTED")
                .contains("PLAN_COMPLETED")
                .contains("TravelKnowledgeService");
        assertThat(eventText).doesNotContain("PLAN_FAILED");
    }

    @Test
    void exportMarkdownAndJsonShouldIncludeStructuredPlanTraceAndTools() {
        Long id = createPlan().getResponseBody().path("id").asLong();

        webTestClient.get()
                .uri("/api/travel-plans/{id}/export?format=markdown", id)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueMatches("Content-Disposition", ".*travel-plan-" + id + "\\.md.*")
                .expectBody(String.class)
                .value(markdown -> assertThat(markdown)
                        .contains("杭州 3 日 AI 旅行计划")
                        .contains("Agent Trace 摘要")
                        .contains("工具调用摘要")
                        .contains("TravelKnowledgeService"));

        webTestClient.get()
                .uri("/api/travel-plans/{id}/export?format=json", id)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().valueMatches("Content-Disposition", ".*travel-plan-" + id + "\\.json.*")
                .expectBody(JsonNode.class)
                .value(json -> {
                    assertThat(json.path("id").asLong()).isEqualTo(id);
                    assertCompletedPlan(json);
                    assertThat(json.path("structuredResult").path("dailyPlans")).hasSize(3);
                });
    }

    @Test
    void exportShouldRejectInvalidFormatAndReturnNotFoundForMissingPlan() {
        Long id = createPlan().getResponseBody().path("id").asLong();

        webTestClient.get()
                .uri("/api/travel-plans/{id}/export?format=pdf", id)
                .exchange()
                .expectStatus().isBadRequest();

        webTestClient.get()
                .uri("/api/travel-plans/999999/export?format=json")
                .exchange()
                .expectStatus().isNotFound();
    }

    private EntityExchangeResult<JsonNode> createPlan() {
        return webTestClient.post()
                .uri("/api/travel-plans")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(validRequest())
                .exchange()
                .expectStatus().isOk()
                .expectBody(JsonNode.class)
                .returnResult();
    }

    private Map<String, Object> validRequest() {
        return Map.of(
                "departureCity", "上海",
                "destination", "杭州",
                "days", 3,
                "budget", "3000元",
                "companions", "2人",
                "interests", "美食,文化,轻松",
                "travelStyle", "轻松慢游"
        );
    }

    private void assertCompletedPlan(JsonNode body) {
        assertThat(body).isNotNull();
        assertThat(body.path("id").asLong()).isPositive();
        assertThat(body.path("status").asText()).isEqualTo(TravelPlanStatus.COMPLETED);
        assertThat(body.path("destination").asText()).isEqualTo("杭州");
        assertThat(body.path("content").asText()).contains("杭州 3 日 AI 旅行计划");
        assertThat(body.path("structuredResult").isMissingNode()).isFalse();
        assertThat(body.path("structuredResultJson").asText()).isNotBlank();
        assertThat(body.path("agentTrace")).isNotEmpty();
        assertThat(body.path("toolCalls")).isNotEmpty();
        assertThat(body.path("completedAt").asText()).isNotBlank();
        assertThat(body.path("error").isNull() || body.path("error").asText().isBlank()).isTrue();
    }
}
