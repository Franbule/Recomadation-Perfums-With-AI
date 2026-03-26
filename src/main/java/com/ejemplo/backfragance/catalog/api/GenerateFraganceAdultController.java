package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.api.GenerateFraganceAdultApi;
import com.ejemplo.backfragance.messaging.application.RecommendationEventService;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class GenerateFraganceAdultController implements GenerateFraganceAdultApi {

    private final RecommendationEventService recommendationEventService;

    public GenerateFraganceAdultController(RecommendationEventService recommendationEventService) {
        this.recommendationEventService = recommendationEventService;
    }

    @Override
    public ResponseEntity<List<Perfume>> generateFraganceAdult(
            String actitud,
            String plan,
            String look,
            String genero) {

        Map<String, String> params = new LinkedHashMap<>();
        params.put("genero",  genero);
        params.put("actitud", actitud);
        params.put("plan",    plan);
        params.put("look",    look);

        List<Perfume> perfumes = recommendationEventService.recommendAndPublish(params, "ADULT");

        return ResponseEntity.ok(perfumes);
    }
}