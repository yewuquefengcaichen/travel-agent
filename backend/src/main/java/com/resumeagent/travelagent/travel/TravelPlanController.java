package com.resumeagent.travelagent.travel;

import jakarta.validation.Valid;
import com.resumeagent.travelagent.travel.export.TravelPlanExportService;
import com.resumeagent.travelagent.travel.model.TravelPlanStreamEvent;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/travel-plans")
public class TravelPlanController {

    private final TravelPlanService travelPlanService;
    private final TravelPlanExportService exportService;

    public TravelPlanController(TravelPlanService travelPlanService, TravelPlanExportService exportService) {
        this.travelPlanService = travelPlanService;
        this.exportService = exportService;
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<TravelPlanStreamEvent>> streamPlan(@Valid @RequestBody TravelPlanRequest request) {
        return travelPlanService.streamPlan(request)
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build());
    }

    @PostMapping
    public Mono<TravelPlanRecordDetail> createPlan(@Valid @RequestBody TravelPlanRequest request) {
        return travelPlanService.createPlan(request);
    }

    @GetMapping
    public Flux<TravelPlanRecordSummary> listPlans() {
        return travelPlanService.listRecentPlans();
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<TravelPlanRecordDetail>> getPlan(@PathVariable Long id) {
        return travelPlanService.getPlan(id)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/export")
    public Mono<ResponseEntity<?>> exportPlan(
            @PathVariable Long id,
            @RequestParam(defaultValue = "markdown") String format
    ) {
        String normalizedFormat = format == null ? "markdown" : format.trim().toLowerCase();
        if (!"markdown".equals(normalizedFormat) && !"md".equals(normalizedFormat) && !"json".equals(normalizedFormat)) {
            return Mono.error(new ResponseStatusException(HttpStatus.BAD_REQUEST, "不支持的导出格式：" + format));
        }

        return travelPlanService.getPlan(id)
                .map(detail -> {
                    if ("json".equals(normalizedFormat)) {
                        return ResponseEntity.ok()
                                .contentType(MediaType.APPLICATION_JSON)
                                .header(HttpHeaders.CONTENT_DISPOSITION, attachmentName(id, "json"))
                                .body(detail);
                    }

                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType("text/markdown;charset=UTF-8"))
                            .header(HttpHeaders.CONTENT_DISPOSITION, attachmentName(id, "md"))
                            .body(exportService.toMarkdown(detail));
                })
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    private String attachmentName(Long id, String extension) {
        return ContentDisposition.attachment()
                .filename("travel-plan-" + id + "." + extension)
                .build()
                .toString();
    }
}
