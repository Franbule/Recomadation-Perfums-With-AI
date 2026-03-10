package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.api.GenerateFraganceAdultApi;
import com.ejemplo.backfragance.catalog.application.FraganceAgent;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class GenerateFraganceAdultController implements GenerateFraganceAdultApi {

    private final FraganceAgent fraganceAgent;

    public GenerateFraganceAdultController(FraganceAgent fraganceAgent) {
        this.fraganceAgent = fraganceAgent;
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

        List<Perfume> perfumes = fraganceAgent.recommendPerfumes(params);

        return ResponseEntity.ok(perfumes);
    }
}