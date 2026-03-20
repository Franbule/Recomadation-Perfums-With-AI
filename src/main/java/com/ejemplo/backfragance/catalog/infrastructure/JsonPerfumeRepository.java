package com.ejemplo.backfragance.catalog.infrastructure;

import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import com.ejemplo.backfragance.model.Perfume;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import java.io.InputStream;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Repository
public class JsonPerfumeRepository implements PerfumeRepository {

    private final List<Perfume> perfumes = new ArrayList<>();

    public JsonPerfumeRepository() {
        loadPerfumes();
    }

    private void loadPerfumes() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            InputStream is = new ClassPathResource("data/perfumes_zara.json").getInputStream();
            JsonNode root = mapper.readTree(is);

            // Cargar perfumes de hombre
            for (JsonNode node : root.get("PerfumeMan")) {
                perfumes.add(parsePerfume(node));
            }

            // Cargar perfumes de mujer
            for (JsonNode node : root.get("PerfumeWoman")) {
                perfumes.add(parsePerfume(node));
            }


            if (root.has("PerfumeBoys")) {
                for (JsonNode node : root.get("PerfumeBoys")) {
                    perfumes.add(parsePerfume(node));
                }
            }


            if (root.has("PerfumeGirls")) {
                for (JsonNode node : root.get("PerfumeGirls")) {
                    perfumes.add(parsePerfume(node));
                }
            }

            System.out.println("=== PERFUMES LOADED ===");
            perfumes.stream()
                    .collect(java.util.stream.Collectors.groupingBy(
                            p -> p.getCategory() != null ? p.getCategory() : "NULL",
                            java.util.stream.Collectors.counting()
                    ))
                    .forEach((cat, count) ->
                            System.out.println("  " + cat + ": " + count + " perfumes")
                    );
            System.out.println("TOTAL: " + perfumes.size() + " perfumes");

        } catch (Exception e) {
            throw new RuntimeException("Failed to load perfumes from JSON", e);
        }
    }

    private Perfume parsePerfume(JsonNode node) {
        Perfume p = new Perfume();
        p.setNameProduct(node.path("NameProduct").asText(null));
        p.setPrice((float) node.path("Price").asDouble(0));
        p.setDescription(node.path("Description").asText(null));
        p.setImage(node.path("Image").asText(null));
        p.setMood(node.path("Mood").asText(null));
        p.setCategory(node.path("Category").asText(null));

        String link = node.path("ProductLink").asText(null);
        p.setProductLink(link != null && !link.isBlank() ? URI.create(link) : null);

        List<String> capacities = new ArrayList<>();
        JsonNode capNode = node.path("Capacity");
        if (capNode.isArray()) {
            capNode.forEach(c -> capacities.add(c.asText()));
        }
        p.setCapacity(capacities);

        JsonNode mc = node.path("MainChords");
        if (!mc.isMissingNode() && !mc.isNull()) {
            // Unificamos todos los acordes posibles (Hombre y Mujer). Si uno no existe en el JSON, asInt(0) le pone 0%
            p.setMainChords("Amaderado: " + mc.path("am").asInt(0) + "% | " +
                    "Cítrico: " + mc.path("ci").asInt(0) + "% | " +
                    "Dulce: " + mc.path("du").asInt(0) + "% | " +
                    "Frutal: " + mc.path("fr").asInt(0) + "% | " +
                    "Floral: " + mc.path("fl").asInt(0) + "%");
        }

        JsonNode dt = node.path("DayTime");
        if (!dt.isMissingNode() && !dt.isNull()) {
            p.setDayTime("Día: " + dt.path("di").asInt(0) + "% | " +
                    "Noche: " + dt.path("no").asInt(0) + "%");
        }

        JsonNode s = node.path("Season");
        if (!s.isMissingNode() && !s.isNull()) {
            p.setSeason("Invierno: " + s.path("in").asInt(0) + "% | " +
                    "Primavera: " + s.path("pr").asInt(0) + "% | " +
                    "Verano: " + s.path("ve").asInt(0) + "% | " +
                    "Otoño: " + s.path("ot").asInt(0) + "%");
        }

        JsonNode pj = node.path("Projection");
        if (!pj.isMissingNode() && !pj.isNull()) {
            p.setProjection("Íntima: " + pj.path("int").asInt(0) + "% | " +
                    "Moderada: " + pj.path("mod").asInt(0) + "% | " +
                    "Fuerte: " + pj.path("fue").asInt(0) + "% | " +
                    "Enorme: " + pj.path("eno").asInt(0) + "%");
        }

        JsonNode l = node.path("Longevity");
        if (!l.isMissingNode() && !l.isNull()) {
            p.setLongevity("Escasa: " + l.path("esc").asInt(0) + "% | " +
                    "Débil: " + l.path("deb").asInt(0) + "% | " +
                    "Moderada: " + l.path("mod").asInt(0) + "% | " +
                    "Duradera: " + l.path("dur").asInt(0) + "% | " +
                    "Muy duradera: " + l.path("mdu").asInt(0) + "%");
        }

        return p;
    }

    @Override
    public List<Perfume> findAll() {
        return new ArrayList<>(perfumes);
    }

    @Override
    public Perfume findById(String id) {
        return perfumes.stream()
                .filter(p -> p.getNameProduct() != null && p.getNameProduct().contains(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Perfume> findByCategory(String category) {
        return perfumes.stream()
                .filter(p -> p.getCategory() != null && p.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    @Override
    public List<Perfume> findByMood(String mood) {
        return perfumes.stream()
                .filter(p -> p.getMood() != null && p.getMood().equalsIgnoreCase(mood))
                .toList();
    }

    public void addPerfume(Perfume perfume) {
        perfumes.add(perfume);
    }
}