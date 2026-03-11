package com.ejemplo.backfragance.plan.api;

import com.ejemplo.backfragance.api.GeneratePlanApi;
import com.ejemplo.backfragance.model.PlanResponse;
import com.ejemplo.backfragance.plan.application.PlanAgent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GeneratePlanController implements GeneratePlanApi {

    private final PlanAgent planAgent;

    public GeneratePlanController(PlanAgent planAgent) {
        this.planAgent = planAgent;
    }

    @Override
    public ResponseEntity<PlanResponse> generatePlan(String descripcion) {
        PlanResponse planResponse = planAgent.analyzePlan(descripcion);
        return ResponseEntity.ok(planResponse);
    }
}