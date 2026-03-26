package com.ejemplo.backfragance.messaging.domain;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record RecommendationResultEvent(
        String requestId,
        String type,
        Map<String, String> params,
        List<String> perfumesRecommended,
        Instant timestamp
) {}
