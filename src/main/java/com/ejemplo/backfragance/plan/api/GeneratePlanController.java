package com.ejemplo.backfragance.plan.api;

import com.ejemplo.backfragance.model.PlanResponse;
import com.ejemplo.backfragance.plan.application.PlanAgent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/generatePlan")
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