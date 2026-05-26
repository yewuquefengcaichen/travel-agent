package com.resumeagent.travelagent.travel;

import com.resumeagent.travelagent.travel.agent.TravelPlanAgentOrchestrator;
import com.resumeagent.travelagent.travel.model.TravelPlanStreamEvent;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import org.springframework.stereotype.Service;

@Service
public class TravelPlanService {

    private final TravelPlanAgentOrchestrator agentOrchestrator;
    private final TravelPlanRecordRepository recordRepository;
    private final TravelJsonCodec jsonCodec;

    public TravelPlanService(
            TravelPlanAgentOrchestrator agentOrchestrator,
            TravelPlanRecordRepository recordRepository,
            TravelJsonCodec jsonCodec
    ) {
        this.agentOrchestrator = agentOrchestrator;
        this.recordRepository = recordRepository;
        this.jsonCodec = jsonCodec;
    }

    public Flux<TravelPlanStreamEvent> streamPlan(TravelPlanRequest request) {
        return agentOrchestrator.streamPlan(request);
    }

    public Mono<TravelPlanRecordDetail> createPlan(TravelPlanRequest request) {
        return agentOrchestrator.streamPlan(request)
                .takeUntil(this::isTerminalEvent)
                .collectList()
                .flatMap(events -> {
                    TravelPlanStreamEvent terminalEvent = events.stream()
                            .filter(this::isTerminalEvent)
                            .reduce((first, second) -> second)
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "旅行计划生成未返回完成事件"));
                    Long recordId = terminalEvent.recordId();
                    if (recordId == null) {
                        throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "旅行计划生成未返回记录 ID");
                    }
                    return getPlan(recordId)
                            .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND, "旅行计划记录不存在")))
                            .flatMap(detail -> {
                                if (TravelPlanStatus.FAILED.equals(detail.status())) {
                                    return Mono.error(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, detail.errorMessage()));
                                }
                                if (TravelPlanStatus.CANCELLED.equals(detail.status())) {
                                    return Mono.error(new ResponseStatusException(HttpStatus.CONFLICT, detail.errorMessage()));
                                }
                                return Mono.just(detail);
                            });
                });
    }

    public Flux<TravelPlanRecordSummary> listRecentPlans() {
        return recordRepository.findRecent(50)
                .map(TravelPlanRecordSummary::from);
    }

    public Mono<TravelPlanRecordDetail> getPlan(Long id) {
        return recordRepository.findById(id)
                .map(record -> TravelPlanRecordDetail.from(record, jsonCodec));
    }

    private boolean isTerminalEvent(TravelPlanStreamEvent event) {
        return "PLAN_COMPLETED".equals(event.type())
                || "PLAN_FAILED".equals(event.type())
                || "PLAN_CANCELLED".equals(event.type());
    }
}
