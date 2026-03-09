package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.api.GenerateFraganceAdultApi;
import com.ejemplo.backfragance.catalog.application.FraganceAgent;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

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

        List<Perfume> perfumes = fraganceAgent.recommendPerfumes(Map.of(
                "actitud", actitud,
                "plan",    plan,
                "look",    look,
                "genero",  genero
        ));

        return ResponseEntity.ok(perfumes);
    }
}