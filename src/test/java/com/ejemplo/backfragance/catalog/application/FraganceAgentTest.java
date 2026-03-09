package com.ejemplo.backfragance.catalog.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.catalog.ports.PerfumeRepository;
import com.ejemplo.backfragance.model.Perfume;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FraganceAgentTest {

    @Mock
    private PerfumeRepository perfumeRepository;

    @Mock
    private LlmClient llmClient;

    private FraganceAgent fraganceAgent;

    @BeforeEach
    void setUp() {
        fraganceAgent = new FraganceAgent(perfumeRepository, llmClient);
    }

    private Perfume createPerfume(String name, String category) {
        Perfume perfume = new Perfume();
        perfume.setNameProduct(name);
        perfume.setCategory(category);
        perfume.setPrice(19.99f);
        perfume.setDescription("Test description");
        perfume.setProductLink(java.net.URI.create("https://example.com"));
        return perfume;
    }

    @Test
    void recommendPerfumes_shouldFilterByGeneroMujer() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Woman 1", "WOMAN - PERFUME"),
                createPerfume("Perfume Woman 2", "WOMAN - PERFUME"),
                createPerfume("Perfume Man 1", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Woman 1", "score": 90},
                {"name": "Perfume Woman 2", "score": 80}
            ]
            """);

        Map<String, String> params = Map.of(
                "actitud", "seguridad",
                "plan", "trabajo",
                "look", "elegante",
                "genero", "mujer"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getCategory().contains("WOMAN")));
    }

    @Test
    void recommendPerfumes_shouldFilterByGeneroHombre() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Woman 1", "WOMAN - PERFUME"),
                createPerfume("Perfume Man 1", "MAN - PERFUME"),
                createPerfume("Perfume Man 2", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Man 1", "score": 90},
                {"name": "Perfume Man 2", "score": 80}
            ]
            """);

        Map<String, String> params = Map.of(
                "actitud", "energia",
                "plan", "fiesta",
                "look", "casual",
                "genero", "hombre"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getCategory().contains("MAN")));
    }

    @Test
    void recommendPerfumes_shouldFilterByGeneroWoman() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Woman 1", "WOMAN - PERFUME"),
                createPerfume("Perfume Man 1", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Woman 1", "score": 90}
            ]
            """);

        Map<String, String> params = Map.of(
                "actitud", "seguridad",
                "plan", "trabajo",
                "look", "elegante",
                "genero", "woman"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(1, result.size());
        assertTrue(result.getFirst().getCategory().contains("WOMAN"));
    }

    @Test
    void recommendPerfumes_shouldFilterByGeneroMan() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Woman 1", "WOMAN - PERFUME"),
                createPerfume("Perfume Man 1", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Man 1", "score": 90}
            ]
            """);

        Map<String, String> params = Map.of(
                "genero", "man"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(1, result.size());
        assertTrue(result.getFirst().getCategory().contains("MAN"));
    }

    @Test
    void recommendPerfumes_shouldReturnAll_whenGeneroUnknown() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Woman 1", "WOMAN - PERFUME"),
                createPerfume("Perfume Man 1", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Woman 1", "score": 90},
                {"name": "Perfume Man 1", "score": 80}
            ]
            """);

        Map<String, String> params = Map.of(
                "genero", "desconocido"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(2, result.size());
    }

    @Test
    void recommendPerfumes_shouldReturnMatchedPerfumes_whenLlmReturnsValidJson() {
        List<Perfume> catalog = List.of(
                createPerfume("ZARA MAN BLUE", "MAN - PERFUME"),
                createPerfume("ZARA WOMAN PINK", "WOMAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(catalog);

        String llmResponse = """
            [
                {"name": "ZARA MAN BLUE", "score": 85},
                {"name": "ZARA WOMAN PINK", "score": 90}
            ]
            """;
        when(llmClient.generate(anyString())).thenReturn(llmResponse);

        Map<String, String> params = Map.of(
                "actitud", "seguridad",
                "plan", "trabajo",
                "look", "elegante",
                "genero", "man"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(1, result.size());
        assertEquals("ZARA MAN BLUE", result.getFirst().getNameProduct());
    }

    @Test
    void recommendPerfumes_shouldReturnEmpty_whenLlmReturnsInvalidJson() {
        List<Perfume> catalog = List.of(
                createPerfume("ZARA MAN BLUE", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(catalog);
        when(llmClient.generate(anyString())).thenReturn("invalid json");

        Map<String, String> params = Map.of("genero", "man");

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertTrue(result.isEmpty());
    }

    @Test
    void recommendPerfumes_shouldReturnEmpty_whenLlmThrowsException() {
        List<Perfume> catalog = List.of(
                createPerfume("ZARA MAN BLUE", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(catalog);
        when(llmClient.generate(anyString())).thenThrow(new RuntimeException("LLM error"));

        Map<String, String> params = Map.of("genero", "man");

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertTrue(result.isEmpty());
    }

    @Test
    void recommendPerfumes_shouldSetMoodScore_whenMatched() {
        List<Perfume> catalog = List.of(
                createPerfume("ZARA MAN BLUE", "MAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(catalog);

        String llmResponse = """
            [
                {"name": "ZARA MAN BLUE", "score": 85}
            ]
            """;
        when(llmClient.generate(anyString())).thenReturn(llmResponse);

        Map<String, String> params = Map.of("genero", "man");

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(1, result.size());
        assertEquals("85%", result.getFirst().getMood());
    }

    @Test
    void recommendPerfumes_shouldHandleNullCategory() {
        List<Perfume> allPerfumes = List.of(
                createPerfume("Perfume Unknown", null),
                createPerfume("Perfume Woman", "WOMAN - PERFUME")
        );
        when(perfumeRepository.findAll()).thenReturn(allPerfumes);
        when(llmClient.generate(anyString())).thenReturn("""
            [
                {"name": "Perfume Unknown", "score": 90},
                {"name": "Perfume Woman", "score": 80}
            ]
            """);

        Map<String, String> params = Map.of(
                "genero", "mujer"
        );

        List<Perfume> result = fraganceAgent.recommendPerfumes(params);

        assertEquals(2, result.size());
    }
}
