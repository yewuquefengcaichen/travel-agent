package com.resumeagent.travelagent.travel;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import reactor.core.publisher.Flux;

public interface TravelPlanRecordRepository extends ReactiveCrudRepository<TravelPlanRecord, Long> {

    @Query("SELECT * FROM travel_plan_record ORDER BY created_at DESC LIMIT :limit")
    Flux<TravelPlanRecord> findRecent(int limit);
}
