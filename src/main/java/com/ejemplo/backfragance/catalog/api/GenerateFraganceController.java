package com.ejemplo.backfragance.catalog.api;

import com.ejemplo.backfragance.catalog.application.FraganceAgent;
import com.ejemplo.backfragance.model.Perfume;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/generateFragance")
public class GenerateFraganceController {

    private final FraganceAgent fraganceAgent;

    public GenerateFraganceController(FraganceAgent fraganceAgent) {
        this.fraganceAgent = fraganceAgent;
    }

    @GetMapping("/adult")
    public ResponseEntity<List<Perfume>> generateFraganceAdult(
            @RequestParam String actitud,
            @RequestParam String plan,
            @RequestParam String look,
            @RequestParam String genero) {

        List<Perfume> perfumes = fraganceAgent.recommendPerfumes(Map.of(
                "actitud", actitud,
                "plan",    plan,
                "look",    look,
                "genero",  genero
        ));
        return ResponseEntity.ok(perfumes);
    }

    @GetMapping("/kids")
    public ResponseEntity<List<Perfume>> generateFraganceKids(
            @RequestParam String color,
            @RequestParam String superheroe,
            @RequestParam String animal,
            @RequestParam String genero) {

        List<Perfume> perfumes = fraganceAgent.recommendPerfumes(Map.of(
                "color",      color,
                "superheroe", superheroe,
                "animal",     animal,
                "genero",     genero
        ));
        return ResponseEntity.ok(perfumes);
    }
}
