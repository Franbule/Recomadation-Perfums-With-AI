package com.ejemplo.backfragance.look.api;

import com.ejemplo.backfragance.api.GenerateLookApi;
import com.ejemplo.backfragance.api.GeneratePlanApi;
import com.ejemplo.backfragance.look.application.LookAgent;
import com.ejemplo.backfragance.model.LookResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class GenerateLookController implements GenerateLookApi{

    private final LookAgent lookAgent;

    public GenerateLookController(LookAgent lookAgent) {
        this.lookAgent = lookAgent;
    }

    public ResponseEntity<LookResponse> generateLook(@RequestParam("foto") MultipartFile foto) {
        LookResponse lookResponse = lookAgent.analyzeImage(foto);
        return ResponseEntity.ok(lookResponse);
    }
}
