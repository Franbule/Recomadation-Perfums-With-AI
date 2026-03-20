package com.ejemplo.backfragance.catalog.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import com.ejemplo.backfragance.model.Perfume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.util.*;

@Service
public class FraganceAgent {

    private static final Logger log = LoggerFactory.getLogger(FraganceAgent.class);

    private final PerfumeRepository perfumeRepository;
    private final LlmClient llmClient;

    record PerfumeVector(
            double amaderado, double citrico, double dulce, double frutal, double floral, // Chords
            double dia, double noche, // DayTime
            double invierno, double primavera, double verano, double otono, // Season
            double intima, double moderadaP, double fuerte, double enorme, // Projection
            double escasa, double debil, double moderadaL, double duradera, double muyDuradera // Longevity
    ) {}

    record MatrixValues(
            // Hombre: Amaderado, Cítrico, Dulce
            double am, double ci, double duHombre,
            // Mujer: Frutal, Floral, Dulce
            double fr, double fl, double duMujer,
            // Momento del día
            double dia, double noche,
            // Proyección (Ín-Mo-Fu-En)
            double intima, double moderadaP, double fuerte, double enorme,
            // Longevidad (Es-Dé-Mo-Du-MD)
            double escasa, double debil, double moderadaL, double duradera, double muyDuradera
    ) {}

    // --- MATRICES DE DATOS CARGADAS EN MEMORIA ---

    private static final Map<String, MatrixValues> ACTITUD_MATRIX = Map.of(
            "RELAJACION", new MatrixValues(20, 70, 10,  40, 50, 10,  80, 20,  40, 50, 10, 0,   10, 20, 50, 20, 0),
            "SOFISTICACION", new MatrixValues(60, 20, 20,  10, 60, 30,  40, 60,  10, 40, 40, 10,  0, 5, 25, 50, 20),
            "ATREVIMIENTO", new MatrixValues(40, 10, 50,  15, 25, 60,  20, 80,  0, 10, 40, 50,   0, 0, 10, 40, 50),
            "COQUETERIA", new MatrixValues(10, 20, 70,  35, 20, 45,  30, 70,  10, 30, 40, 20,  0, 10, 30, 40, 20),
            "ENERGIA", new MatrixValues(10, 80, 10,  70, 20, 10,  90, 10,  10, 50, 30, 10,  10, 20, 40, 20, 10),
            "SEGURIDAD", new MatrixValues(50, 30, 20,  20, 50, 30,  50, 50,  0, 30, 50, 20,   0, 5, 20, 50, 25)
    );

    private static final Map<String, MatrixValues> PLAN_MATRIX = Map.of(
            "TRABAJO", new MatrixValues(40, 50, 10,  30, 60, 10,  90, 10,  30, 60, 10, 0,   0, 10, 40, 40, 10),
            "DEPORTE", new MatrixValues(10, 85, 5,   75, 20, 5,   95, 5,   40, 50, 10, 0,   20, 30, 40, 10, 0),
            "CITA", new MatrixValues(30, 10, 60,  10, 30, 60,  10, 90,  20, 40, 30, 10,  0, 5, 25, 50, 20),
            "FIESTA", new MatrixValues(20, 10, 70,  20, 20, 60,  0, 100,  0, 10, 40, 50,   0, 0, 10, 40, 50)
    );

    private static final Map<String, MatrixValues> LOOK_MATRIX = Map.of(
            "ELEGANTE", new MatrixValues(60, 25, 15,  10, 70, 20,  30, 70,  10, 50, 30, 10,  0, 5, 30, 45, 20),
            "DEPORTIVO", new MatrixValues(15, 75, 10,  70, 20, 10,  85, 15,  20, 60, 20, 0,   10, 20, 50, 20, 0),
            "URBAN", new MatrixValues(40, 30, 30,  35, 30, 35,  50, 50,  10, 40, 40, 10,  0, 10, 30, 40, 20),
            "HIPPIE", new MatrixValues(70, 20, 10,  30, 50, 20,  60, 40,  10, 40, 40, 10,  0, 10, 40, 40, 10),
            "CASUAL", new MatrixValues(30, 40, 30,  40, 40, 20,  70, 30,  20, 60, 20, 0,   5, 15, 50, 25, 5)
    );

    // Vector comodín por si al usuario se le cuela algún parámetro mal escrito
    private static final MatrixValues DEFAULT_MATRIX = new MatrixValues(33, 33, 34, 33, 33, 34, 50, 50, 25, 25, 25, 25, 20, 20, 20, 20, 20);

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
                        return cat.equals("WOMAN");

                    } else if (genero.equalsIgnoreCase("hombre") || genero.equalsIgnoreCase("man")) {
                        return cat.equals("MAN");

                    } else if (genero.equalsIgnoreCase("niña") || genero.equalsIgnoreCase("girls")) {
                        return cat.equals("GIRL - PERFUME");

                    } else if (genero.equalsIgnoreCase("niño") || genero.equalsIgnoreCase("boys")) {
                        return cat.equals("BOY - PERFUME");
                    }

                    return true;
                })
                .toList();

        PerfumeVector perfilIdeal = calcularPerfilIdeal(params);

        List<Perfume> top15catalog = catalog.stream()
                .sorted(Comparator.comparingDouble(p -> calcularDistancia(p, perfilIdeal, genero)))
                .limit(15)
                .toList();

        try{
            String prompt = buildPrompt(params, top15catalog);
            String response = llmClient.generate(prompt);
            log.info("=== LLM RAW RESPONSE ===\n{}", response);
            return parseResponse(response, top15catalog);
        } catch(Exception e){
            log.warn("Error calling LLM: {}", e.getMessage());
            return List.of();
        }

    }

    // --- MÉTODOS PRIVADOS DE LÓGICA MATEMÁTICA ---
    private PerfumeVector calcularPerfilIdeal(Map<String, String> params) {
        // 1. Extraer selecciones asegurando mayúsculas y quitando tildes/espacios
        String actitudStr = params.getOrDefault("actitud", "").toUpperCase().replace("Ó", "O").replace("Í", "I");
        String planStr = params.getOrDefault("plan", "").toUpperCase();
        String lookStr = params.getOrDefault("look", "").toUpperCase();
        String generoStr = params.getOrDefault("genero", "").toLowerCase();

        // 2. Obtener los vectores (o uno por defecto si falla el string)
        MatrixValues vActitud = ACTITUD_MATRIX.getOrDefault(actitudStr, DEFAULT_MATRIX);
        MatrixValues vPlan = PLAN_MATRIX.getOrDefault(planStr, DEFAULT_MATRIX);
        MatrixValues vLook = LOOK_MATRIX.getOrDefault(lookStr, DEFAULT_MATRIX);

        // 3. Determinar la ESTACIÓN REAL según el mes de ejecución
        int mes = LocalDate.now().getMonthValue();
        double inv = 0, pri = 0, ver = 0, oto = 0;

        if (mes == 12 || mes == 1 || mes == 2) inv = 100.0;
        else if (mes >= 3 && mes <= 5) pri = 100.0;
        else if (mes >= 6 && mes <= 8) ver = 100.0;
        else if (mes >= 9 && mes <= 11) oto = 100.0;

        // 4. Calcular los PROMEDIOS (Dividimos entre 3: Actitud + Plan + Look)
        double dulcePromedio = (generoStr.contains("mujer") || generoStr.contains("woman")) ?
                (vActitud.duMujer() + vPlan.duMujer() + vLook.duMujer()) / 3.0 :
                (vActitud.duHombre() + vPlan.duHombre() + vLook.duHombre()) / 3.0;

        return new PerfumeVector(
                // Acordes Hombre
                (vActitud.am() + vPlan.am() + vLook.am()) / 3.0,
                (vActitud.ci() + vPlan.ci() + vLook.ci()) / 3.0,
                dulcePromedio, // Dulce se adapta según género
                // Acordes Mujer
                (vActitud.fr() + vPlan.fr() + vLook.fr()) / 3.0,
                (vActitud.fl() + vPlan.fl() + vLook.fl()) / 3.0,
                // DayTime
                (vActitud.dia() + vPlan.dia() + vLook.dia()) / 3.0,
                (vActitud.noche() + vPlan.noche() + vLook.noche()) / 3.0,
                // Season (100% dependiente de la fecha real)
                inv, pri, ver, oto,
                // Projection
                (vActitud.intima() + vPlan.intima() + vLook.intima()) / 3.0,
                (vActitud.moderadaP() + vPlan.moderadaP() + vLook.moderadaP()) / 3.0,
                (vActitud.fuerte() + vPlan.fuerte() + vLook.fuerte()) / 3.0,
                (vActitud.enorme() + vPlan.enorme() + vLook.enorme()) / 3.0,
                // Longevity
                (vActitud.escasa() + vPlan.escasa() + vLook.escasa()) / 3.0,
                (vActitud.debil() + vPlan.debil() + vLook.debil()) / 3.0,
                (vActitud.moderadaL() + vPlan.moderadaL() + vLook.moderadaL()) / 3.0,
                (vActitud.duradera() + vPlan.duradera() + vLook.duradera()) / 3.0,
                (vActitud.muyDuradera() + vPlan.muyDuradera() + vLook.muyDuradera()) / 3.0
        );
    }

    private double calcularDistancia(Perfume p, PerfumeVector ideal, String genero) {

        // 1. Acordes Principales (Depende del género)
        String chords = p.getMainChords() != null ? p.getMainChords() : "";
        double distChords = 0.0;

        if (genero.equals("hombre") || genero.equals("man")) {
            double am = extractPercentage("Amaderado", chords);
            double ci = extractPercentage("Cítrico", chords);
            double du = extractPercentage("Dulce", chords);
            distChords = Math.pow(am - ideal.amaderado(), 2) +
                    Math.pow(ci - ideal.citrico(), 2) +
                    Math.pow(du - ideal.dulce(), 2);
        } else {
            double fr = extractPercentage("Frutal", chords);
            double fl = extractPercentage("Floral", chords);
            double du = extractPercentage("Dulce", chords);
            distChords = Math.pow(fr - ideal.frutal(), 2) +
                    Math.pow(fl - ideal.floral(), 2) +
                    Math.pow(du - ideal.dulce(), 2);
        }

        // 2. Momento del Día (DayTime)
        String time = p.getDayTime() != null ? p.getDayTime() : "";
        double dia = extractPercentage("Día", time);
        double noche = extractPercentage("Noche", time);

        double distTime = Math.pow(dia - ideal.dia(), 2) +
                Math.pow(noche - ideal.noche(), 2);

        // 3. Estación (Season)
        String season = p.getSeason() != null ? p.getSeason() : "";
        double inv = extractPercentage("Invierno", season);
        double pri = extractPercentage("Primavera", season);
        double ver = extractPercentage("Verano", season);
        double oto = extractPercentage("Otoño", season);

        double distSeason = Math.pow(inv - ideal.invierno(), 2) +
                Math.pow(pri - ideal.primavera(), 2) +
                Math.pow(ver - ideal.verano(), 2) +
                Math.pow(oto - ideal.otono(), 2);

        // 4. Proyección (Projection)
        String proj = p.getProjection() != null ? p.getProjection() : "";
        double inti = extractPercentage("Íntima", proj);
        double modP = extractPercentage("Moderada", proj);
        double fue = extractPercentage("Fuerte", proj);
        double eno = extractPercentage("Enorme", proj);

        double distProj = Math.pow(inti - ideal.intima(), 2) +
                Math.pow(modP - ideal.moderadaP(), 2) +
                Math.pow(fue - ideal.fuerte(), 2) +
                Math.pow(eno - ideal.enorme(), 2);

        // 5. Longevidad (Longevity)
        String longi = p.getLongevity() != null ? p.getLongevity() : "";
        double esc = extractPercentage("Escasa", longi);
        double deb = extractPercentage("Débil", longi);
        double modL = extractPercentage("Moderada", longi);
        double dur = extractPercentage("Duradera", longi);
        double muy = extractPercentage("Muy duradera", longi); // Funciona aunque en tu Excel ponga "Muy duradera/Eterna"

        double distLong = Math.pow(esc - ideal.escasa(), 2) +
                Math.pow(deb - ideal.debil(), 2) +
                Math.pow(modL - ideal.moderadaL(), 2) +
                Math.pow(dur - ideal.duradera(), 2) +
                Math.pow(muy - ideal.muyDuradera(), 2);

        // 6. Sumamos todos los errores y sacamos la Raíz Cuadrada (Distancia Euclidiana Real)
        return Math.sqrt(distChords + distTime + distSeason + distProj + distLong);
    }

    /**
     * Método auxiliar para extraer el número de un string como "Amaderado: 40% | Cítrico: 15%"
     */
    private double extractPercentage(String keyword, String text) {
        if (text == null || text.isEmpty()) return 0.0;

        try {
            // Esta expresión regular busca la palabra clave, ignora lo que haya hasta los dos puntos,
            // y captura los números que van justo antes del '%'
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(keyword + "[^:]*?:\\s*(\\d+)");
            java.util.regex.Matcher matcher = pattern.matcher(text);

            if (matcher.find()) {
                return Double.parseDouble(matcher.group(1));
            }
        } catch (Exception e) {
            log.warn("Error extrayendo porcentaje para {} en el texto: {}", keyword, text);
        }

        return 0.0;
    }

    // --- METODOS DE LLM ---
    private String buildPrompt(Map<String, String> params, List<Perfume> catalog) {
        StringBuilder profileStr = new StringBuilder();
        params.forEach((key, value) ->
                profileStr.append("- ").append(key).append(": ").append(value).append("\n")
        );

        StringBuilder catalogStr = new StringBuilder();
        catalog.forEach(p -> catalogStr
                .append("- Name: ").append(p.getNameProduct())
                .append(" | Description: ").append(p.getDescription())
                .append(" | Notes: ").append(p.getMainChords())
                .append("\n")
        );

        // 🔥 LOGS DE DEBUG
        log.info("=== CATALOG SIZE: {} perfumes ===", catalog.size());
        log.info("=== FIRST 3 PERFUMES ===");
        catalog.stream().limit(3).forEach(p ->
                log.info("  - {}", p.getNameProduct())
        );

        String prompt = """
        You are a perfume expert. Based on the user profile below, select exactly 6 perfumes
        from the catalog that best match the profile.
        
        I have already mathematically filtered the top 15 best perfumes. 
        Use the description of each perfume to evaluate its fit: consider notes, style,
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
        - Assign a "score" from 75 to 100 based on how well the perfume matches the profile.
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