package com.ejemplo.backfragance.actitud.api;

import com.ejemplo.backfragance.actitud.application.ActitudAgent;
import com.ejemplo.backfragance.model.ActitudResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/generateActitud")
@CrossOrigin(origins = "http://localhost:5173")
public class GenerateActitudController {

    private final ActitudAgent actitudAgent;

    public GenerateActitudController(ActitudAgent actitudAgent) {
        this.actitudAgent = actitudAgent;
    }

    @GetMapping
    public ResponseEntity<ActitudResponse> generateActitud(@RequestParam("descripcion") String descripcion) {
        ActitudResponse actitudResponse = actitudAgent.analyzeDescription(descripcion);
        return ResponseEntity.ok(actitudResponse);
    }
}