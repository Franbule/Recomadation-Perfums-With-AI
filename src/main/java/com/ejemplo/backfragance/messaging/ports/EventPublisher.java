package com.ejemplo.backfragance.messaging.ports;

import com.ejemplo.backfragance.messaging.domain.RecommendationResultEvent;

public interface EventPublisher {
    void publishResult(RecommendationResultEvent event);
}
