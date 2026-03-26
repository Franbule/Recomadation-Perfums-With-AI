package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.api.GenerateFraganceKidsApi;
import com.ejemplo.backfragance.messaging.application.RecommendationEventService;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class GenerateFraganceKidsController implements GenerateFraganceKidsApi {

    private final RecommendationEventService recommendationEventService;

    public GenerateFraganceKidsController(RecommendationEventService recommendationEventService) {
        this.recommendationEventService = recommendationEventService;
    }

    @Override
    public ResponseEntity<List<Perfume>> generateFraganceKids(
            String color,
            String superheroe,
            String animal,
            String genero) {

        List<Perfume> perfumes = recommendationEventService.recommendAndPublish(Map.of(
                "color",      color,
                "superheroe", superheroe,
                "animal",     animal,
                "genero",     genero
        ), "KIDS");

        return ResponseEntity.ok(perfumes);
    }
}