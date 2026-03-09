package com.ejemplo.backfragance.actitud.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.model.ActitudResponse;
import org.springframework.stereotype.Component;

@Component
public class ActitudAgent {

    private final LlmClient llmClient;

    public ActitudAgent(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    public ActitudResponse analyzeDescription(String description) {
        String prompt = """
                Analyze this description and determine the person's attitude or vibe: "%s"
                
                Return ONLY a JSON object with this exact format (no other text):
                {"actitud": "ATTITUDE", "description": "2-3 sentence description"}
                
                Attitude must be one of: seguridad, relajacion, sofisticacion, atrevimiento, coqueteria, energia
                
                Consider the person's mood, energy level, and overall feeling described.
                """.formatted(description);

        try {
            String response = llmClient.generate(prompt);

            return parseResponse(response);
        } catch (Exception e) {
            return new ActitudResponse(ActitudResponse.ActitudEnum.SEGURIDAD, "Valor por defecto, ERROR: " + e.getMessage());
        }

    }

    private ActitudResponse parseResponse(String response) {
        try {
            String lowerResponse = response.toLowerCase();

            ActitudResponse.ActitudEnum actitudType;
            if (lowerResponse.contains("seguridad") || lowerResponse.contains("confidence") || lowerResponse.contains("confident") || lowerResponse.contains("secure")) {
                actitudType = ActitudResponse.ActitudEnum.SEGURIDAD;
            } else if (lowerResponse.contains("relajacion") || lowerResponse.contains("relax") || lowerResponse.contains("relaxed") || lowerResponse.contains("calm") || lowerResponse.contains("chill")) {
                actitudType = ActitudResponse.ActitudEnum.RELAJACION;
            } else if (lowerResponse.contains("sofisticacion") || lowerResponse.contains("sophisticated") || lowerResponse.contains("elegance") || lowerResponse.contains("classy")) {
                actitudType = ActitudResponse.ActitudEnum.SOFISTICACION;
            } else if (lowerResponse.contains("atrevimiento") || lowerResponse.contains("bold") || lowerResponse.contains("daring") || lowerResponse.contains("adventurous")) {
                actitudType = ActitudResponse.ActitudEnum.ATREVIMIENTO;
            } else if (lowerResponse.contains("coqueteria") || lowerResponse.contains("flirty") || lowerResponse.contains("charming") || lowerResponse.contains("seductive")) {
                actitudType = ActitudResponse.ActitudEnum.COQUETERIA;
            } else if (lowerResponse.contains("energia") || lowerResponse.contains("energy") || lowerResponse.contains("energetic") || lowerResponse.contains("vibrant") || lowerResponse.contains("dynamic")) {
                actitudType = ActitudResponse.ActitudEnum.ENERGIA;
            } else {
                actitudType = ActitudResponse.ActitudEnum.SEGURIDAD;
            }

            return new ActitudResponse(actitudType, response);
        } catch (Exception e) {
            return new ActitudResponse(ActitudResponse.ActitudEnum.SEGURIDAD, response);
        }
    }
}
