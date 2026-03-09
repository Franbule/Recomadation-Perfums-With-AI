package com.ejemplo.backfragance.look.application;

import com.ejemplo.backfragance.look.ports.VisionClient;
import com.ejemplo.backfragance.model.ActitudResponse;
import com.ejemplo.backfragance.model.LookResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class LookAgent {
    
    private final VisionClient visionClient;

    public LookAgent(VisionClient visionClient) {
        this.visionClient = visionClient;
    }

    public LookResponse analyzeImage(MultipartFile image) {
        String prompt = """
            Analyze this image and determine the fashion style.
            
            Return ONLY a JSON object with this exact format (no other text):
            {"look": "STYLE", "description": "2-3 sentence description"}
            
            Style must be one of: casual, elegante, deportivo, urban, hippie
            
            Choose the most appropriate style based on the clothing and overall appearance.
            """;

        try {
            String response = visionClient.analyze(image, prompt);

            return parseResponse(response);
        } catch (Exception e) {
            return new LookResponse(LookResponse.LookEnum.CASUAL, "Valor por defecto, ERROR: " + e.getMessage());
        }

    }

    private LookResponse parseResponse(String response) {
        try {
            String lowerResponse = response.toLowerCase();
            
            LookResponse.LookEnum lookType;
            if (lowerResponse.contains("casual")) {
                lookType = LookResponse.LookEnum.CASUAL;
            } else if (lowerResponse.contains("elegante") || lowerResponse.contains("elegant") || lowerResponse.contains("formal")) {
                lookType = LookResponse.LookEnum.ELEGANTE;
            } else if (lowerResponse.contains("deportivo") || lowerResponse.contains("sporty") || lowerResponse.contains("athletic")) {
                lookType = LookResponse.LookEnum.DEPORTIVO;
            } else if (lowerResponse.contains("urban") || lowerResponse.contains("street")) {
                lookType = LookResponse.LookEnum.URBAN;
            } else if (lowerResponse.contains("hippie") || lowerResponse.contains("bohemian") || lowerResponse.contains("boho")) {
                lookType = LookResponse.LookEnum.HIPPIE;
            } else {
                lookType = LookResponse.LookEnum.CASUAL;
            }
            
            return new LookResponse(lookType, response);
        } catch (Exception e) {
            return new LookResponse(LookResponse.LookEnum.CASUAL, response);
        }
    }
}
