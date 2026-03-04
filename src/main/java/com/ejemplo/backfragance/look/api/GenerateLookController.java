package com.ejemplo.backfragance.look.api;

import com.ejemplo.backfragance.look.application.LookAgent;
import com.ejemplo.backfragance.model.LookResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/generateLook")
@CrossOrigin(origins = "http://localhost:5173")
public class GenerateLookController {

    private final LookAgent lookAgent;

    public GenerateLookController(LookAgent lookAgent) {
        this.lookAgent = lookAgent;
    }

    @PostMapping
    public ResponseEntity<LookResponse> generateLook(@RequestParam("foto") MultipartFile foto) {
        LookResponse lookResponse = lookAgent.analyzeImage(foto);
        return ResponseEntity.ok(lookResponse);
    }
}
