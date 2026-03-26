package com.ejemplo.backfragance.messaging.application;

import com.ejemplo.backfragance.catalog.application.FraganceAgent;
import com.ejemplo.backfragance.messaging.domain.RecommendationResultEvent;
import com.ejemplo.backfragance.messaging.ports.EventPublisher;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class RecommendationEventService {

    private final FraganceAgent fraganceAgent;
    private final EventPublisher eventPublisher;

    public RecommendationEventService(FraganceAgent fraganceAgent, EventPublisher eventPublisher) {
        this.fraganceAgent = fraganceAgent;
        this.eventPublisher = eventPublisher;
    }

    public List<Perfume> recommendAndPublish(Map<String, String> params, String type) {
        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        eventPublisher.publishResult(new RecommendationResultEvent(
                UUID.randomUUID().toString(),
                type,
                params,
                result.stream().map(Perfume::getNameProduct).toList(),
                Instant.now()
        ));

        return result;
    }
}
