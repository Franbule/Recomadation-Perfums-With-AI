package com.ejemplo.backfragance.look.application;

import com.ejemplo.backfragance.look.ports.VisionClient;
import com.ejemplo.backfragance.model.LookResponse;
import com.ejemplo.backfragance.model.LookResponse.LookEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LookAgentTest {

    @Mock
    private VisionClient visionClient;

    @Mock
    private MultipartFile image;

    private LookAgent lookAgent;

    @BeforeEach
    void setUp() {
        lookAgent = new LookAgent(visionClient);
    }

    @Test
    void analyzeImage_shouldReturnCasual_whenLlmReturnsCasual() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("{\"look\": \"casual\", \"description\": \"Estilo informal\"}");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.CASUAL, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnElegante_whenLlmReturnsElegante() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("{\"look\": \"elegante\", \"description\": \"Estilo elegante\"}");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.ELEGANTE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnElegante_whenLlmReturnsElegant() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Very elegant person");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.ELEGANTE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnElegante_whenLlmReturnsFormal() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Looks very formal");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.ELEGANTE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnDeportivo_whenLlmReturnsDeportivo() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("{\"look\": \"deportivo\", \"description\": \"Ropa deportiva\"}");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.DEPORTIVO, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnDeportivo_whenLlmReturnsSporty() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Very sporty look");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.DEPORTIVO, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnDeportivo_whenLlmReturnsAthletic() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Athletic clothing style");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.DEPORTIVO, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnUrban_whenLlmReturnsUrban() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("{\"look\": \"urban\", \"description\": \"Estilo urbano\"}");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.URBAN, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnUrban_whenLlmReturnsStreet() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Street style clothing");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.URBAN, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnHippie_whenLlmReturnsHippie() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("{\"look\": \"hippie\", \"description\": \"Estilo hippie\"}");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.HIPPIE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnHippie_whenLlmReturnsBohemian() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Bohemian fashion style");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.HIPPIE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnHippie_whenLlmReturnsBoho() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("Boho chic look");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.HIPPIE, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnCasual_whenNoKnownKeyword() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenReturn("random response without keywords");

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.CASUAL, result.getLook());
    }

    @Test
    void analyzeImage_shouldReturnCasual_whenVisionClientThrowsException() {
        when(visionClient.analyze(any(MultipartFile.class), anyString()))
                .thenThrow(new RuntimeException("Vision API error"));

        LookResponse result = lookAgent.analyzeImage(image);

        assertEquals(LookEnum.CASUAL, result.getLook());
    }
}
