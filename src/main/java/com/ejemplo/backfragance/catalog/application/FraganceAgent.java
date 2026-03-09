package com.ejemplo.backfragance.catalog.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import com.ejemplo.backfragance.model.Perfume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FraganceAgent {

    private static final Logger log = LoggerFactory.getLogger(FraganceAgent.class);

    private final PerfumeRepository perfumeRepository;
    private final LlmClient llmClient;

    public FraganceAgent(PerfumeRepository perfumeRepository, LlmClient llmClient) {
        this.perfumeRepository = perfumeRepository;
        this.llmClient = llmClient;
    }

    public List<Perfume> recommendPerfumes(Map<String, String> params) {
        String genero = params.getOrDefault("genero", "");

        List<Perfume> allPerfumes = perfumeRepository.findAll();

        List<Perfume> catalog = allPerfumes.stream()
                .filter(p -> {
                    if (p.getCategory() == null) return true;
                    String cat = p.getCategory().toUpperCase();

                    if (genero.equalsIgnoreCase("mujer") || genero.equalsIgnoreCase("woman")) {
                        return cat.equals("WOMAN - PERFUME");

                    } else if (genero.equalsIgnoreCase("hombre") || genero.equalsIgnoreCase("man")) {
                        return cat.equals("MAN - PERFUME");

                    } else if (genero.equalsIgnoreCase("niña") || genero.equalsIgnoreCase("girls")) {
                        return cat.equals("GIRL - PERFUME");

                    } else if (genero.equalsIgnoreCase("niño") || genero.equalsIgnoreCase("boys")) {
                        return cat.equals("BOY - PERFUME");
                    }

                    return true;
                })
                .toList();

        try{
            String prompt = buildPrompt(params, catalog);
            String response = llmClient.generate(prompt);
            log.info("=== LLM RAW RESPONSE ===\n{}", response);
            return parseResponse(response, catalog);
        } catch(Exception e){
            log.warn("Error calling LLM: {}", e.getMessage());
            return List.of();
        }

    }

    private String buildPrompt(Map<String, String> params, List<Perfume> catalog) {
        StringBuilder profileStr = new StringBuilder();
        params.forEach((key, value) ->
                profileStr.append("- ").append(key).append(": ").append(value).append("\n")
        );

        StringBuilder catalogStr = new StringBuilder();
        catalog.forEach(p -> catalogStr.append("- ").append(p.getNameProduct()).append("\n"));

        // 🔥 LOGS DE DEBUG
        log.info("=== CATALOG SIZE: {} perfumes ===", catalog.size());
        log.info("=== FIRST 3 PERFUMES ===");
        catalog.stream().limit(3).forEach(p ->
                log.info("  - {}", p.getNameProduct())
        );

        String prompt = """
        You are a perfume expert. Based on the user profile below, select exactly 6 perfumes \\
        from the catalog that best match the profile.
                
        Use the description of each perfume to evaluate its fit: consider notes, style, \\
        occasion, and gender when assigning a match score.
        Based on the following user profile, recommend 6 perfumes from the catalog.
        
        User Profile:
        %s

        Available perfumes (name | description):
        %s

        Rules:
        - Return ONLY a JSON array, no markdown, no explanation.
        - Include exactly 6 items.
        - Use the EXACT perfume name as it appears in the catalog.
        - Assign a "score" from 0 to 100 based on how well the perfume matches the profile.
        - Sort results from highest to lowest score.

        Format: [{"name": "Exact Perfume Name", "score": 85}, ...]
        """.formatted(profileStr, catalogStr);

        log.info("=== PROMPT SENT TO LLM ===\n{}", prompt);

        return prompt;
    }

    private List<Perfume> parseResponse(String response, List<Perfume> catalog) {
        String clean = response
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();

        // Mapa de nombre → score
        Map<String, String> llmScores = new HashMap<>();
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode array = mapper.readTree(clean);
            array.forEach(node -> {
                String name  = node.get("name").asText().trim().toLowerCase();
                String score = node.get("score").asText().trim() + "%";
                llmScores.put(name, score);
            });
        } catch (Exception e) {
            log.warn("Could not parse LLM response as JSON: {}", clean);
            return List.of();
        }

        return catalog.stream()
                .filter(p -> {
                    if (p.getNameProduct() == null) return false;
                    String productName = p.getNameProduct().toLowerCase();
                    return llmScores.keySet().stream().anyMatch(productName::startsWith);
                })
                .map(p -> {
                    String productName = p.getNameProduct().toLowerCase();
                    String score = llmScores.entrySet().stream()
                            .filter(e -> productName.startsWith(e.getKey()))
                            .map(Map.Entry::getValue)
                            .findFirst()
                            .orElse(null);
                    p.setMood(score); // ej: "85%"
                    return p;
                })
                .toList();
    }
}