package com.ejemplo.backfragance.messaging.application;

import com.ejemplo.backfragance.messaging.domain.RecommendationResultEvent;
import com.ejemplo.backfragance.messaging.infrastructure.persistence.AdultRecommendationRecord;
import com.ejemplo.backfragance.messaging.infrastructure.persistence.AdultRecommendationRecordRepository;
import com.ejemplo.backfragance.messaging.infrastructure.persistence.KidsRecommendationRecord;
import com.ejemplo.backfragance.messaging.infrastructure.persistence.KidsRecommendationRecordRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pulsar.common.schema.SchemaType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.Instant;
import java.util.Map;

@Service
public class RecommendationRecordConsumer {

    private static final Logger log = LoggerFactory.getLogger(RecommendationRecordConsumer.class);

    private final AdultRecommendationRecordRepository adultRepository;
    private final KidsRecommendationRecordRepository kidsRepository;
    private final ObjectMapper objectMapper;

    public RecommendationRecordConsumer(AdultRecommendationRecordRepository adultRepository,
                                        KidsRecommendationRecordRepository kidsRepository,
                                        ObjectMapper objectMapper) {
        this.adultRepository = adultRepository;
        this.kidsRepository = kidsRepository;
        this.objectMapper = objectMapper;
    }

    @PulsarListener(
            topics = "${pulsar.topics.recommendation-results}",
            subscriptionName = "analytics-sub",
            schemaType = SchemaType.STRING
    )
    public void handle(String payload) {
        try {
            RecommendationResultEvent event = objectMapper.readValue(payload, RecommendationResultEvent.class);
            String season = deriveSeason(event.timestamp());
            String perfumesJson = objectMapper.writeValueAsString(event.perfumesRecommended());
            Map<String, String> params = event.params();

            if ("KIDS".equalsIgnoreCase(event.type())) {
                KidsRecommendationRecord record = KidsRecommendationRecord.builder()
                        .requestId(event.requestId())
                        .genero(params.get("genero"))
                        .color(params.get("color"))
                        .superheroe(params.get("superheroe"))
                        .animal(params.get("animal"))
                        .perfumesRecommended(perfumesJson)
                        .season(season)
                        .timestamp(event.timestamp())
                        .build();
                kidsRepository.save(record);
                log.info("Saved kids recommendation record: requestId={}, genero={}", record.getRequestId(), record.getGenero());
            } else {
                AdultRecommendationRecord record = AdultRecommendationRecord.builder()
                        .requestId(event.requestId())
                        .genero(params.get("genero"))
                        .actitud(params.get("actitud"))
                        .plan(params.get("plan"))
                        .look(params.get("look"))
                        .perfumesRecommended(perfumesJson)
                        .season(season)
                        .timestamp(event.timestamp())
                        .build();
                adultRepository.save(record);
                log.info("Saved adult recommendation record: requestId={}, genero={}", record.getRequestId(), record.getGenero());
            }
        } catch (Exception e) {
            log.error("Failed to process recommendation event: {}", e.getMessage());
        }
    }

    private String deriveSeason(Instant timestamp) {
        int month = timestamp.atZone(ZoneId.of("Europe/Madrid")).getMonthValue();
        if (month == 12 || month <= 2) return "INVIERNO";
        if (month <= 5) return "PRIMAVERA";
        if (month <= 8) return "VERANO";
        return "OTONO";
    }
}
