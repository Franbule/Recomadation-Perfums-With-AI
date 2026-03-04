package com.ejemplo.backfragance.plan.api;

import com.ejemplo.backfragance.model.PlanResponse;
import com.ejemplo.backfragance.plan.application.PlanAgent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/generatePlan")
@CrossOrigin(origins = "http://localhost:5173")
public class GeneratePlanController {

    private final PlanAgent planAgent;

    public GeneratePlanController(PlanAgent planAgent) {
        this.planAgent = planAgent;
    }

    @GetMapping
    public ResponseEntity<PlanResponse> generatePlan(@RequestParam("descripcion") String descripcion) {
        PlanResponse planResponse = planAgent.analyzePlan(descripcion);
        return ResponseEntity.ok(planResponse);
    }
}