package com.ejemplo.backfragance.actitud.api;

import com.ejemplo.backfragance.actitud.application.ActitudAgent;
import com.ejemplo.backfragance.model.ActitudResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/generateActitud")
public class GenerateActitudController {

    private final ActitudAgent actitudAgent;

    public GenerateActitudController(ActitudAgent actitudAgent) {
        this.actitudAgent = actitudAgent;
    }

    @PostMapping
    public ResponseEntity<ActitudResponse> generateActitud(@RequestParam("foto") MultipartFile foto) {
        ActitudResponse actitudResponse = actitudAgent.analyzeImage(foto);
        return ResponseEntity.ok(actitudResponse);
    }
}
