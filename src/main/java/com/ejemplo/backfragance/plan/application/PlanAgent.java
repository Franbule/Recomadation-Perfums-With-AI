package com.ejemplo.backfragance.plan.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.model.PlanResponse;
import org.springframework.stereotype.Component;

@Component
public class PlanAgent {

    private final LlmClient llmClient;

    public PlanAgent(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    public PlanResponse analyzePlan(String description) {
        String prompt = """
                The user describes their plan as: "%s"
                
                Classify it into exactly ONE of these categories:
                - trabajo
                - cita romantica
                - en casita
                - gym
                - fiesta
                
                Respond ONLY with a JSON object, no explanation, no markdown:
                {"plan": "trabajo", "description": "brief reason"}
                """.formatted(description);
        try{
            String response = llmClient.generate(prompt);
            return parseResponse(response);
        } catch (Exception e) {
            return new PlanResponse(PlanResponse.PlanEnum.TRABAJO, "Valor por defecto, ERROR: " + e.getMessage());
        }

    }

    private PlanResponse parseResponse(String response) {
        try {
            String clean = response.replaceAll("```json", "").replaceAll("```", "").trim();

            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(clean);
            String plan = node.path("plan").asText("trabajo").toLowerCase().trim();

            PlanResponse.PlanEnum planType = switch (plan) {
                case "cita romantica" -> PlanResponse.PlanEnum.CITA_ROMANTICA;
                case "en casita" -> PlanResponse.PlanEnum.EN_CASITA;
                case "gym" -> PlanResponse.PlanEnum.GYM;
                case "fiesta" -> PlanResponse.PlanEnum.FIESTA;
                default -> PlanResponse.PlanEnum.TRABAJO;
            };

            String desc = node.path("description").asText(response);
            return new PlanResponse(planType, desc);

        } catch (Exception e) {
            return new PlanResponse(PlanResponse.PlanEnum.TRABAJO, response);
        }
    }
}