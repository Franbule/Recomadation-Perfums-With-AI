package com.ejemplo.backfragance.actitud.application;

import com.ejemplo.backfragance.catalog.ports.LlmClient;
import com.ejemplo.backfragance.model.ActitudResponse;
import com.ejemplo.backfragance.model.ActitudResponse.ActitudEnum;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActitudAgentTest {

    //Mockeamos el cliente LLM para evitar tests lentos y costosos llamando IA
    @Mock
    private LlmClient llmClient;

    private ActitudAgent actitudAgent;

    @BeforeEach
    void setUp() {
        actitudAgent = new ActitudAgent(llmClient);
    }

    @Test
    void analyzeDescription_shouldReturnSeguridad_whenLlmReturnsSeguridad() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"seguridad\", \"description\": \"Persona segura de sí misma\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Soy muy seguro de mi mismo");

        assertEquals(ActitudEnum.SEGURIDAD, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnSeguridad_whenLlmReturnsConfidence() {
        when(llmClient.generate(anyString()))
                .thenReturn("I feel very confident today");

        ActitudResponse result = actitudAgent.analyzeDescription("I'm confident");

        assertEquals(ActitudEnum.SEGURIDAD, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnRelajacion_whenLlmReturnsRelax() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"relajacion\", \"description\": \"Estado relajado\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Quiero estar tranquilo");

        assertEquals(ActitudEnum.RELAJACION, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnRelajacion_whenLlmReturnsRelaxed() {
        when(llmClient.generate(anyString()))
                .thenReturn("Feeling very relaxed and calm");

        ActitudResponse result = actitudAgent.analyzeDescription("estoy muy relajado");

        assertEquals(ActitudEnum.RELAJACION, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnSofisticacion_whenLlmReturnsSophisticated() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"sofisticacion\", \"description\": \"Muy elegante\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Tengo un estilo elegante");

        assertEquals(ActitudEnum.SOFISTICACION, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnSofisticacion_whenLlmReturnsClassy() {
        when(llmClient.generate(anyString()))
                .thenReturn("Very classy and sophisticated person");

        ActitudResponse result = actitudAgent.analyzeDescription("soy muy classy");

        assertEquals(ActitudEnum.SOFISTICACION, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnAtrevimiento_whenLlmReturnsBold() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"atrevimiento\", \"description\": \"Muy osado\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Me gusta arriesgarme");

        assertEquals(ActitudEnum.ATREVIMIENTO, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnAtrevimiento_whenLlmReturnsDaring() {
        when(llmClient.generate(anyString()))
                .thenReturn("Very daring and adventurous");

        ActitudResponse result = actitudAgent.analyzeDescription("soy muy daring");

        assertEquals(ActitudEnum.ATREVIMIENTO, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnCoqueteria_whenLlmReturnsFlirty() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"coqueteria\", \"description\": \"Muy coqueto\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Quiero gustar a alguien");

        assertEquals(ActitudEnum.COQUETERIA, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnCoqueteria_whenLlmReturnsSeductive() {
        when(llmClient.generate(anyString()))
                .thenReturn("Very seductive and charming");

        ActitudResponse result = actitudAgent.analyzeDescription("soy muy seductive");

        assertEquals(ActitudEnum.COQUETERIA, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnEnergia_whenLlmReturnsEnergy() {
        when(llmClient.generate(anyString()))
                .thenReturn("{\"actitud\": \"energia\", \"description\": \"Muy energetic\"}");

        ActitudResponse result = actitudAgent.analyzeDescription("Tengo mucha energia");

        assertEquals(ActitudEnum.ENERGIA, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnEnergia_whenLlmReturnsVibrant() {
        when(llmClient.generate(anyString()))
                .thenReturn("Feeling very vibrant and dynamic");

        ActitudResponse result = actitudAgent.analyzeDescription("estoy muy vibrant");

        assertEquals(ActitudEnum.ENERGIA, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnSeguridad_whenResponseIsEmpty() {
        when(llmClient.generate(anyString()))
                .thenReturn("");

        ActitudResponse result = actitudAgent.analyzeDescription("test");

        assertEquals(ActitudEnum.SEGURIDAD, result.getActitud());
    }

    @Test
    void analyzeDescription_shouldReturnSeguridad_whenResponseHasNoKnownKeyword() {
        when(llmClient.generate(anyString()))
                .thenReturn("random response without keywords");

        ActitudResponse result = actitudAgent.analyzeDescription("test");

        assertEquals(ActitudEnum.SEGURIDAD, result.getActitud());
    }

    /*
    @Test
    void analyzeDescription_shouldReturnSeguridad_whenLlmThrowsException() {
        when(llmClient.generate(anyString()))
                .thenThrow(new RuntimeException("LLM error"));

        ActitudResponse result = actitudAgent.analyzeDescription("test");

        assertEquals(ActitudEnum.SEGURIDAD, result.getActitud());
    }
    */
}
