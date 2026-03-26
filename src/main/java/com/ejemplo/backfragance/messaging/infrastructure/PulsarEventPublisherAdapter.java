package com.ejemplo.backfragance.messaging.infrastructure;

import com.ejemplo.backfragance.messaging.domain.RecommendationResultEvent;
import com.ejemplo.backfragance.messaging.ports.EventPublisher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;

@Component
public class PulsarEventPublisherAdapter implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PulsarEventPublisherAdapter.class);

    private final PulsarTemplate<String> pulsarTemplate;
    private final ObjectMapper objectMapper;

    @Value("${pulsar.topics.recommendation-results}")
    private String resultTopic;

    public PulsarEventPublisherAdapter(PulsarTemplate<String> pulsarTemplate, ObjectMapper objectMapper) {
        this.pulsarTemplate = pulsarTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void publishResult(RecommendationResultEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            pulsarTemplate.sendAsync(resultTopic, payload)
                    .whenComplete((msgId, ex) -> {
                        if (ex != null) {
                            log.warn("Failed to publish recommendation event [{}]: {}", event.requestId(), ex.getMessage());
                        } else {
                            log.info("Published recommendation event: requestId={}, msgId={}", event.requestId(), msgId);
                        }
                    });
        } catch (JsonProcessingException e) {
            log.warn("Failed to serialize recommendation event [{}]: {}", event.requestId(), e.getMessage());
        }
    }
}
