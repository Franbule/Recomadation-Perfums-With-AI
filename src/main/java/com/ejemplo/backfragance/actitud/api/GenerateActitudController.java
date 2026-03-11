package com.ejemplo.backfragance.actitud.api;

import com.ejemplo.backfragance.actitud.application.ActitudAgent;
import com.ejemplo.backfragance.api.GenerateActitudApi;
import com.ejemplo.backfragance.model.ActitudResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GenerateActitudController implements GenerateActitudApi {

    private final ActitudAgent actitudAgent;

    public GenerateActitudController(ActitudAgent actitudAgent) {
        this.actitudAgent = actitudAgent;
    }

    @Override
    public ResponseEntity<ActitudResponse> generateActitud(String descripcion) {
        ActitudResponse actitudResponse = actitudAgent.analyzeDescription(descripcion);
        return ResponseEntity.ok(actitudResponse);
    }
}