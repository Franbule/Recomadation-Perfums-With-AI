package com.ejemplo.backfragance.catalog.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import com.ejemplo.backfragance.model.Perfume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FraganceAgent {

    private static final Logger log = LoggerFactory.getLogger(FraganceAgent.class);

    private final PerfumeRepository perfumeRepository;
    private final LlmClient llmClient;

    public FraganceAgent(PerfumeRepository perfumeRepository, LlmClient llmClient) {
        this.perfumeRepository = perfumeRepository;
        this.llmClient = llmClient;
    }

    public List<Perfume> recommendPerfumes(String actitud, String plan, String look, String genero) {
        List<Perfume> allPerfumes = perfumeRepository.findAll();

        // Filtrar por género antes de pasarlo al LLM
        List<Perfume> catalog = allPerfumes.stream()
                .filter(p -> {
                    if (p.getCategory() == null) return true;
                    String cat = p.getCategory().toUpperCase();
                    if (genero.equalsIgnoreCase("mujer") || genero.equalsIgnoreCase("woman")) {
                        return cat.contains("WOMAN") || cat.contains("MUJER");
                    } else if (genero.equalsIgnoreCase("hombre") || genero.equalsIgnoreCase("man")) {
                        return cat.contains("MAN") && !cat.contains("WOMAN");
                    }
                    return true; // si género no reconocido, devuelve todo
                })
                .toList();

        String prompt = buildPrompt(actitud, plan, look, genero, catalog);
        String response = llmClient.generate(prompt);
        log.info("=== LLM RAW RESPONSE ===\n{}", response);
        return parseResponse(response, catalog);
    }

    private String buildPrompt(String actitud, String plan, String look, String genero, List<Perfume> catalog) {
        StringBuilder catalogStr = new StringBuilder();
        for (Perfume p : catalog) {
            catalogStr.append("- ").append(p.getNameProduct()).append("\n");
        }

        return """
                Based on the following user profile, recommend 3 to 5 perfumes from the catalog.
                
                User Profile:
                - Actitud: %s
                - Plan: %s
                - Look: %s
                - Género: %s
                
                Available perfumes for %s (use EXACTLY these names):
                %s
                
                Respond ONLY with a JSON array of perfume names, no explanation, no markdown.
                Example: ["Perfume A", "Perfume B"]
                """.formatted(actitud, plan, look, genero, genero, catalogStr);
    }

    private List<Perfume> parseResponse(String response, List<Perfume> catalog) {
        String clean = response
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();

        // Extraer los nombres que devolvió el LLM del JSON array
        List<String> llmNames = new ArrayList<>();
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            com.fasterxml.jackson.databind.JsonNode array = mapper.readTree(clean);
            array.forEach(node -> llmNames.add(node.asText().trim().toLowerCase()));
        } catch (Exception e) {
            log.warn("Could not parse LLM response as JSON: {}", clean);
            return List.of();
        }

        // Buscar en catálogo: el nombre del perfume empieza con lo que dijo el LLM
        return catalog.stream()
                .filter(p -> {
                    if (p.getNameProduct() == null) return false;
                    String productName = p.getNameProduct().toLowerCase();
                    return llmNames.stream().anyMatch(productName::startsWith);
                })
                .toList();
    }
}