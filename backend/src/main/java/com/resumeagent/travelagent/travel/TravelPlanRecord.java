package com.resumeagent.travelagent.travel;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

@Table("travel_plan_record")
public class TravelPlanRecord {

    @Id
    private Long id;

    @Column("departure_city")
    private String departureCity;

    private String destination;

    private int days;

    private String budget;

    private String companions;

    private String interests;

    @Column("travel_style")
    private String travelStyle;

    private String status;

    private String content;

    @Column("error_message")
    private String errorMessage;

    @Column("request_json")
    private String requestJson;

    @Column("structured_result_json")
    private String structuredResultJson;

    @Column("agent_trace_json")
    private String agentTraceJson;

    @Column("tool_calls_json")
    private String toolCallsJson;

    @Column("created_at")
    private LocalDateTime createdAt;

    @Column("updated_at")
    private LocalDateTime updatedAt;

    @Column("completed_at")
    private LocalDateTime completedAt;

    public static TravelPlanRecord generating(TravelPlanRequest request) {
        LocalDateTime now = LocalDateTime.now();
        TravelPlanRecord record = new TravelPlanRecord();
        record.setDepartureCity(request.departureCity());
        record.setDestination(request.destination());
        record.setDays(request.days());
        record.setBudget(request.budget());
        record.setCompanions(request.companions());
        record.setInterests(request.interests());
        record.setTravelStyle(request.travelStyle());
        record.setStatus(TravelPlanStatus.GENERATING);
        record.setContent("");
        record.setCreatedAt(now);
        record.setUpdatedAt(now);
        return record;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDepartureCity() {
        return departureCity;
    }

    public void setDepartureCity(String departureCity) {
        this.departureCity = departureCity;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public String getBudget() {
        return budget;
    }

    public void setBudget(String budget) {
        this.budget = budget;
    }

    public String getCompanions() {
        return companions;
    }

    public void setCompanions(String companions) {
        this.companions = companions;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }

    public String getTravelStyle() {
        return travelStyle;
    }

    public void setTravelStyle(String travelStyle) {
        this.travelStyle = travelStyle;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getRequestJson() {
        return requestJson;
    }

    public void setRequestJson(String requestJson) {
        this.requestJson = requestJson;
    }

    public String getStructuredResultJson() {
        return structuredResultJson;
    }

    public void setStructuredResultJson(String structuredResultJson) {
        this.structuredResultJson = structuredResultJson;
    }

    public String getAgentTraceJson() {
        return agentTraceJson;
    }

    public void setAgentTraceJson(String agentTraceJson) {
        this.agentTraceJson = agentTraceJson;
    }

    public String getToolCallsJson() {
        return toolCallsJson;
    }

    public void setToolCallsJson(String toolCallsJson) {
        this.toolCallsJson = toolCallsJson;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
}
