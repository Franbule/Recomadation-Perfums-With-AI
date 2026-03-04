package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.catalog.application.FraganceAgent;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/generateFragance")
@CrossOrigin(origins = "http://localhost:5173")
public class GenerateFraganceController {

    private final FraganceAgent fraganceAgent;

    public GenerateFraganceController(FraganceAgent fraganceAgent) {
        this.fraganceAgent = fraganceAgent;
    }

    @GetMapping
    public ResponseEntity<List<Perfume>> generateFragance(
            @RequestParam String actitud,
            @RequestParam String plan,
            @RequestParam String look,
            @RequestParam String genero) {

        List<Perfume> perfumes = fraganceAgent.recommendPerfumes(actitud, plan, look, genero);
        return ResponseEntity.ok(perfumes);
    }
}
